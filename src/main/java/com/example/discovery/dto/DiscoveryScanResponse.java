package com.example.discovery.dto;

import com.example.discovery.enums.JobStatus;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DiscoveryScanResponse {
    private String jobId;
    private String baseUrl;
    private JobStatus status;
    private Instant createdAt;
    private Instant startedAt;
    private Instant finishedAt;
    private Summary summary = new Summary();
    private List<EndpointResultDto> endpoints = new ArrayList<>();

    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public JobStatus getStatus() { return status; }
    public void setStatus(JobStatus status) { this.status = status; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }
    public Summary getSummary() { return summary; }
    public void setSummary(Summary summary) { this.summary = summary; }
    public List<EndpointResultDto> getEndpoints() { return endpoints; }
    public void setEndpoints(List<EndpointResultDto> endpoints) { this.endpoints = endpoints; }

    public static class Summary {
        private int totalEndpoints;
        private int activeCount;
        private int protectedCount;
        private int notFoundCount;
        private int unknownCount;
        private int methodNotAllowedCount;

        public int getTotalEndpoints() { return totalEndpoints; }
        public void setTotalEndpoints(int totalEndpoints) { this.totalEndpoints = totalEndpoints; }
        public int getActiveCount() { return activeCount; }
        public void setActiveCount(int activeCount) { this.activeCount = activeCount; }
        public int getProtectedCount() { return protectedCount; }
        public void setProtectedCount(int protectedCount) { this.protectedCount = protectedCount; }
        public int getNotFoundCount() { return notFoundCount; }
        public void setNotFoundCount(int notFoundCount) { this.notFoundCount = notFoundCount; }
        public int getUnknownCount() { return unknownCount; }
        public void setUnknownCount(int unknownCount) { this.unknownCount = unknownCount; }
        public int getMethodNotAllowedCount() { return methodNotAllowedCount; }
        public void setMethodNotAllowedCount(int methodNotAllowedCount) { this.methodNotAllowedCount = methodNotAllowedCount; }
    }
}
