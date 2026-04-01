package com.example.discovery.service;

import com.example.discovery.dto.DiscoveryScanRequest;
import com.example.discovery.dto.DiscoveryScanResponse;
import com.example.discovery.dto.EndpointResultDto;
import com.example.discovery.entity.DiscoveryJob;
import com.example.discovery.entity.EndpointResult;
import com.example.discovery.enums.EndpointStatus;
import com.example.discovery.enums.JobStatus;
import com.example.discovery.enums.SourceType;
import com.example.discovery.repo.DiscoveryJobRepository;
import com.example.discovery.repo.EndpointResultRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.Collectors;

@Service
public class DiscoveryService {

    private final DiscoveryJobRepository jobRepository;
    private final EndpointResultRepository resultRepository;
    private final RequestExecutor requestExecutor;
    private final EndpointNormalizer normalizer;
    private final HeuristicEndpointGenerator generator;

    @Value("${api.discovery.default-timeout-ms:2500}")
    private int defaultTimeoutMs;

    @Value("${api.discovery.concurrency:6}")
    private int defaultConcurrency;

    @Value("${api.discovery.max-candidates:40}")
    private int defaultMaxCandidates;

    public DiscoveryService(DiscoveryJobRepository jobRepository,
                            EndpointResultRepository resultRepository,
                            RequestExecutor requestExecutor,
                            EndpointNormalizer normalizer,
                            HeuristicEndpointGenerator generator) {
        this.jobRepository = jobRepository;
        this.resultRepository = resultRepository;
        this.requestExecutor = requestExecutor;
        this.normalizer = normalizer;
        this.generator = generator;
    }

    public DiscoveryScanResponse scan(DiscoveryScanRequest request) {
        DiscoveryJob job = new DiscoveryJob();
        job.setId(UUID.randomUUID().toString());
        job.setBaseUrl(trimTrailingSlash(request.getBaseUrl()));
        job.setStatus(JobStatus.RUNNING);
        job.setCreatedAt(Instant.now());
        job.setStartedAt(Instant.now());
        jobRepository.save(job);

        try {
            String bearer = ensureBearer(request.getJwtToken());
            int timeout = request.getTimeoutMs() != null ? request.getTimeoutMs() : defaultTimeoutMs;
            int concurrency = request.getConcurrency() != null ? request.getConcurrency() : defaultConcurrency;
            List<String> methods = normalizeMethods(request.getMethods());

            LinkedHashSet<String> candidates = new LinkedHashSet<>();
            List<String> seeds = request.getSeedPaths() == null || request.getSeedPaths().isEmpty()
                    ? defaultSeeds()
                    : request.getSeedPaths();

            for (String seed : seeds) {
                candidates.add(normalizer.ensureRelativePath(seed));
            }

            List<EndpointResult> allResults = new ArrayList<>();
            Set<String> expanded = new LinkedHashSet<>();

            int rounds = Math.max(1, request.getMaxDepth() == null ? 1 : request.getMaxDepth());
            for (int round = 0; round < rounds; round++) {
                List<String> toProbe = candidates.stream()
                        .filter(path -> !expanded.contains(path))
                        .limit(defaultMaxCandidates)
                        .collect(Collectors.toList());
                if (toProbe.isEmpty()) {
                    break;
                }
                expanded.addAll(toProbe);
                List<EndpointResult> roundResults = probeBatch(job.getId(), job.getBaseUrl(), bearer, timeout, concurrency, methods, toProbe, SourceType.USER_SEED);
                allResults.addAll(roundResults);

                for (EndpointResult active : roundResults.stream().filter(r -> r.getStatus() == EndpointStatus.ACTIVE).collect(Collectors.toList())) {
                    for (String heuristic : generator.generate(active.getNormalizedPath())) {
                        candidates.add(heuristic);
                    }
                }
            }

            List<String> heuristics = candidates.stream()
                    .filter(path -> !expanded.contains(path))
                    .limit(defaultMaxCandidates)
                    .collect(Collectors.toList());
            if (!heuristics.isEmpty()) {
                allResults.addAll(probeBatch(job.getId(), job.getBaseUrl(), bearer, timeout, concurrency, Collections.singletonList("GET"), heuristics, SourceType.HEURISTIC));
            }

            persistResults(job, allResults);
            job.setStatus(JobStatus.COMPLETED);
            job.setFinishedAt(Instant.now());
            job.setTotalEndpoints((int) allResults.stream().map(EndpointResult::getNormalizedPath).distinct().count());
            job.setActiveCount(countDistinctPaths(allResults, EndpointStatus.ACTIVE));
            job.setProtectedCount(countDistinctPaths(allResults, EndpointStatus.PROTECTED));
            job.setNotFoundCount(countDistinctPaths(allResults, EndpointStatus.NOT_FOUND));
            job.setUnknownCount(countDistinctPaths(allResults, EndpointStatus.UNKNOWN));
            job.setMethodNotAllowedCount(countDistinctPaths(allResults, EndpointStatus.METHOD_NOT_ALLOWED));
            jobRepository.save(job);

            return buildResponse(job, allResults);
        } catch (Exception ex) {
            job.setStatus(JobStatus.FAILED);
            job.setFinishedAt(Instant.now());
            job.setMessage(ex.getMessage());
            jobRepository.save(job);
            throw new IllegalStateException("Discovery scan failed: " + ex.getMessage(), ex);
        }
    }

    public DiscoveryScanResponse getReport(String jobId) {
        DiscoveryJob job = jobRepository.findById(jobId)
                .orElseThrow(() -> new NoSuchElementException("Job not found: " + jobId));
        List<EndpointResult> results = resultRepository.findByJobIdOrderByNormalizedPathAscMethodAsc(jobId);
        return buildResponse(job, results);
    }

    private List<EndpointResult> probeBatch(String jobId,
                                            String baseUrl,
                                            String bearer,
                                            int timeout,
                                            int concurrency,
                                            List<String> methods,
                                            List<String> paths,
                                            SourceType sourceType) throws InterruptedException {
        ExecutorService executor = Executors.newFixedThreadPool(Math.max(1, concurrency));
        try {
            List<Future<EndpointResult>> futures = new ArrayList<>();
            for (String path : paths) {
                for (String method : methods) {
                    futures.add(executor.submit(() -> probeOne(jobId, baseUrl, bearer, timeout, path, method, sourceType)));
                }
            }
            List<EndpointResult> out = new ArrayList<>();
            for (Future<EndpointResult> future : futures) {
                try {
                    out.add(future.get());
                } catch (ExecutionException e) {
                    EndpointResult failed = new EndpointResult();
                    failed.setJobId(jobId);
                    failed.setBaseUrl(baseUrl);
                    failed.setMethod("GET");
                    failed.setRawUrl(baseUrl);
                    failed.setNormalizedPath("/");
                    failed.setStatus(EndpointStatus.UNKNOWN);
                    failed.setSourceType(sourceType);
                    failed.setHttpStatus(0);
                    failed.setContentType("");
                    failed.setConfidence(0.0);
                    failed.setBodySnippet("");
                    failed.setNote("TASK_ERROR: " + e.getCause().getClass().getSimpleName());
                    failed.setCreatedAt(Instant.now());
                    out.add(failed);
                }
            }
            return out;
        } finally {
            executor.shutdownNow();
        }
    }

    private EndpointResult probeOne(String jobId, String baseUrl, String bearer, int timeout, String path, String method, SourceType sourceType) {
        String normalizedPath = normalizer.ensureRelativePath(path);
        String probePath = materializeProbePath(normalizedPath);
        String rawUrl = normalizer.joinPath(baseUrl, probePath);
        ProbeOutcome outcome = requestExecutor.execute(rawUrl, normalizedPath, method, bearer, timeout);
        EndpointStatus status = classify(outcome);
        EndpointResult result = new EndpointResult();
        result.setJobId(jobId);
        result.setBaseUrl(baseUrl);
        result.setRawUrl(rawUrl);
        result.setNormalizedPath(normalizedPath);
        result.setMethod(method.toUpperCase());
        result.setStatus(status);
        result.setSourceType(sourceType);
        result.setHttpStatus(outcome.getHttpStatus());
        result.setContentType(outcome.getContentType());
        result.setConfidence(confidence(status, outcome));
        result.setBodySnippet(outcome.getBodySnippet());
        result.setNote(outcome.getNote());
        result.setCreatedAt(Instant.now());
        return result;
    }

    private EndpointStatus classify(ProbeOutcome outcome) {
        int code = outcome.getHttpStatus();
        if (code >= 200 && code < 300) {
            if (outcome.isLoginLike()) {
                return EndpointStatus.PROTECTED;
            }
            return EndpointStatus.ACTIVE;
        }
        if (code == 401 || code == 403) {
            return EndpointStatus.PROTECTED;
        }
        if (code == 404) {
            return EndpointStatus.NOT_FOUND;
        }
        if (code == 405) {
            return EndpointStatus.METHOD_NOT_ALLOWED;
        }
        if (code == 0) {
            return EndpointStatus.UNKNOWN;
        }
        return EndpointStatus.UNKNOWN;
    }

    private double confidence(EndpointStatus status, ProbeOutcome outcome) {
        switch (status) {
            case ACTIVE:
                return outcome.getHttpStatus() >= 200 && outcome.getHttpStatus() < 300 ? 0.95 : 0.8;
            case PROTECTED:
                return 0.9;
            case NOT_FOUND:
                return 0.92;
            case METHOD_NOT_ALLOWED:
                return 0.75;
            default:
                return 0.4;
        }
    }

    private void persistResults(DiscoveryJob job, List<EndpointResult> results) {
        resultRepository.saveAll(results);
    }

    private DiscoveryScanResponse buildResponse(DiscoveryJob job, List<EndpointResult> results) {
        DiscoveryScanResponse response = new DiscoveryScanResponse();
        response.setJobId(job.getId());
        response.setBaseUrl(job.getBaseUrl());
        response.setStatus(job.getStatus());
        response.setCreatedAt(job.getCreatedAt());
        response.setStartedAt(job.getStartedAt());
        response.setFinishedAt(job.getFinishedAt());
        DiscoveryScanResponse.Summary summary = new DiscoveryScanResponse.Summary();
        summary.setTotalEndpoints(job.getTotalEndpoints());
        summary.setActiveCount(job.getActiveCount());
        summary.setProtectedCount(job.getProtectedCount());
        summary.setNotFoundCount(job.getNotFoundCount());
        summary.setUnknownCount(job.getUnknownCount());
        summary.setMethodNotAllowedCount(job.getMethodNotAllowedCount());
        response.setSummary(summary);

        Map<String, List<EndpointResult>> groupedByPath = new LinkedHashMap<>();
        for (EndpointResult r : results) {
            groupedByPath.computeIfAbsent(r.getNormalizedPath(), k -> new ArrayList<>()).add(r);
        }

        List<EndpointResultDto> dtos = new ArrayList<>();
        for (Map.Entry<String, List<EndpointResult>> entry : groupedByPath.entrySet()) {
            List<EndpointResult> group = entry.getValue();
            EndpointResult best = group.stream()
                    .min((a, b) -> {
                        int rankCompare = Integer.compare(rank(a.getStatus()), rank(b.getStatus()));
                        if (rankCompare != 0) {
                            return rankCompare;
                        }
                        return Double.compare(b.getConfidence(), a.getConfidence());
                    })
                    .orElse(group.get(0));
            EndpointResultDto dto = toDto(best);
            dto.setMethods(group.stream().map(EndpointResult::getMethod).distinct().sorted().collect(Collectors.toList()));
            dtos.add(dto);
        }
        response.setEndpoints(dtos);
        return response;
    }

    private int rank(EndpointStatus status) {
        switch (status) {
            case ACTIVE: return 0;
            case PROTECTED: return 1;
            case METHOD_NOT_ALLOWED: return 2;
            case UNKNOWN: return 3;
            case NOT_FOUND:
            default: return 4;
        }
    }


    private int countDistinctPaths(List<EndpointResult> results, EndpointStatus status) {
        return (int) results.stream()
                .filter(r -> r.getStatus() == status)
                .map(EndpointResult::getNormalizedPath)
                .distinct()
                .count();
    }

    private EndpointResultDto toDto(EndpointResult r) {
        EndpointResultDto dto = new EndpointResultDto();
        dto.setRawUrl(r.getRawUrl());
        dto.setNormalizedPath(r.getNormalizedPath());
        dto.setMethod(r.getMethod());
        dto.setMethods(Collections.singletonList(r.getMethod()));
        dto.setStatus(r.getStatus());
        dto.setSourceType(r.getSourceType());
        dto.setHttpStatus(r.getHttpStatus());
        dto.setContentType(r.getContentType());
        dto.setConfidence(r.getConfidence());
        dto.setBodySnippet(r.getBodySnippet());
        dto.setNote(r.getNote());
        return dto;
    }


    private String materializeProbePath(String path) {
        return path
                .replace("{id}", "1")
                .replace("{uuid}", "123e4567-e89b-12d3-a456-426614174000")
                .replace("{name}", "sample")
                .replace("{value}", "sample");
    }

    private String ensureBearer(String token) {
        String t = token.trim();
        if (t.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return t;
        }
        return "Bearer " + t;
    }

    private String trimTrailingSlash(String baseUrl) {
        String b = baseUrl.trim();
        return b.endsWith("/") ? b.substring(0, b.length() - 1) : b;
    }

    private List<String> defaultSeeds() {
        return Arrays.asList(
                "/api/users",
                "/api/admin",
                "/api/health",
                "/api/status",
                "/api/orders",
                "/api/products",
                "/graphql"
        );
    }

    private List<String> normalizeMethods(List<String> methods) {
        if (methods == null || methods.isEmpty()) {
            return Arrays.asList("GET", "POST", "PUT", "DELETE");
        }
        LinkedHashSet<String> set = new LinkedHashSet<>();
        for (String m : methods) {
            if (m != null && !m.trim().isEmpty()) {
                set.add(m.trim().toUpperCase());
            }
        }
        if (set.isEmpty()) {
            set.addAll(Arrays.asList("GET", "POST", "PUT", "DELETE"));
        }
        return new ArrayList<>(set);
    }
}
