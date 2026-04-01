package com.example.discovery.service;

import org.springframework.stereotype.Component;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

@Component
public class EndpointNormalizer {

    public String normalizePath(String baseUrl, String absoluteUrl) {
        try {
            URI base = URI.create(baseUrl);
            URI target = URI.create(absoluteUrl);
            String basePath = base.getPath() == null ? "" : base.getPath();
            String path = target.getPath() == null ? "" : target.getPath();
            if (path.startsWith(basePath)) {
                path = path.substring(basePath.length());
            }
            if (path.isEmpty()) {
                path = "/";
            }
            if (!path.startsWith("/")) {
                path = "/" + path;
            }
            path = path.replaceAll("/{2,}", "/");
            path = replaceDynamicSegments(path);
            return path;
        } catch (Exception e) {
            return absoluteUrl;
        }
    }

    public String joinPath(String baseUrl, String candidatePath) {
        String trimmedBase = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        String trimmedPath = candidatePath.startsWith("/") ? candidatePath : "/" + candidatePath;
        return trimmedBase + trimmedPath;
    }

    public String ensureRelativePath(String path) {
        String p = path == null ? "" : path.trim();
        if (p.isEmpty()) {
            return "/";
        }
        if (!p.startsWith("/")) {
            p = "/" + p;
        }
        return p.replaceAll("/{2,}", "/");
    }

    private String replaceDynamicSegments(String path) {
        List<String> segments = Arrays.stream(path.split("/"))
                .filter(s -> !s.isEmpty())
                .map(segment -> {
                    if (segment.matches("[0-9]+")) return "{id}";
                    if (segment.matches("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[1-5][0-9a-fA-F]{3}-[89abAB][0-9a-fA-F]{3}-[0-9a-fA-F]{12}")) return "{id}";
                    return segment;
                })
                .collect(Collectors.toList());
        return "/" + String.join("/", segments);
    }
}
