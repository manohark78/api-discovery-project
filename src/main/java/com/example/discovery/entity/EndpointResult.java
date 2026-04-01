package com.example.discovery.entity;

import com.example.discovery.enums.EndpointStatus;
import com.example.discovery.enums.SourceType;

import javax.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "endpoint_results")
public class EndpointResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String jobId;

    @Column(nullable = false, length = 1000)
    private String baseUrl;

    @Column(nullable = false, length = 1000)
    private String rawUrl;

    @Column(nullable = false, length = 500)
    private String normalizedPath;

    @Column(nullable = false)
    private String method;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EndpointStatus status;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SourceType sourceType;

    private int httpStatus;

    @Column(length = 200)
    private String contentType;

    private double confidence;

    @Column(length = 1000)
    private String bodySnippet;

    @Column(length = 1000)
    private String note;

    private Instant createdAt;

    public Long getId() { return id; }
    public String getJobId() { return jobId; }
    public void setJobId(String jobId) { this.jobId = jobId; }
    public String getBaseUrl() { return baseUrl; }
    public void setBaseUrl(String baseUrl) { this.baseUrl = baseUrl; }
    public String getRawUrl() { return rawUrl; }
    public void setRawUrl(String rawUrl) { this.rawUrl = rawUrl; }
    public String getNormalizedPath() { return normalizedPath; }
    public void setNormalizedPath(String normalizedPath) { this.normalizedPath = normalizedPath; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public EndpointStatus getStatus() { return status; }
    public void setStatus(EndpointStatus status) { this.status = status; }
    public SourceType getSourceType() { return sourceType; }
    public void setSourceType(SourceType sourceType) { this.sourceType = sourceType; }
    public int getHttpStatus() { return httpStatus; }
    public void setHttpStatus(int httpStatus) { this.httpStatus = httpStatus; }
    public String getContentType() { return contentType; }
    public void setContentType(String contentType) { this.contentType = contentType; }
    public double getConfidence() { return confidence; }
    public void setConfidence(double confidence) { this.confidence = confidence; }
    public String getBodySnippet() { return bodySnippet; }
    public void setBodySnippet(String bodySnippet) { this.bodySnippet = bodySnippet; }
    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
