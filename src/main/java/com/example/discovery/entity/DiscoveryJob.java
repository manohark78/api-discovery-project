package com.example.discovery.entity;

import com.example.discovery.enums.JobStatus;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "discovery_jobs")
public class DiscoveryJob {

    @Id
    private String id;

    @Column(nullable = false, length = 1000)
    private String baseUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private JobStatus status;

    @Column(nullable = false)
    private Instant createdAt;

    private Instant startedAt;
    private Instant finishedAt;

    @Column(length = 2000)
    private String message;

    private int totalEndpoints;
    private int activeCount;
    private int protectedCount;
    private int notFoundCount;
    private int unknownCount;
    private int methodNotAllowedCount;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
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
    public String getMessage() { return message; }
    public void setMessage(String message) { this.message = message; }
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
