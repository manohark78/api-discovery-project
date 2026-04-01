package com.example.discovery.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.List;

public class DiscoveryScanRequest {

    @NotBlank
    private String baseUrl;

    @NotBlank
    private String jwtToken;

    private List<String> seedPaths = new ArrayList<>();

    private Integer maxDepth = 1;

    private Integer timeoutMs;

    private Integer concurrency;

    private List<String> methods = new ArrayList<>();

    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getJwtToken() { return jwtToken; }
    public void setJwtToken(String jwtToken) { this.jwtToken = jwtToken; }
    public List<String> getSeedPaths() { return seedPaths; }
    public void setSeedPaths(List<String> seedPaths) { this.seedPaths = seedPaths; }
    public Integer getMaxDepth() { return maxDepth; }
    public void setMaxDepth(Integer maxDepth) { this.maxDepth = maxDepth; }
    public Integer getTimeoutMs() { return timeoutMs; }
    public void setTimeoutMs(Integer timeoutMs) { this.timeoutMs = timeoutMs; }
    public Integer getConcurrency() { return concurrency; }
    public void setConcurrency(Integer concurrency) { this.concurrency = concurrency; }
    public List<String> getMethods() { return methods; }
    public void setMethods(List<String> methods) { this.methods = methods; }
}
