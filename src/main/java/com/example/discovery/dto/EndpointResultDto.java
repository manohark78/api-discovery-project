package com.example.discovery.dto;

import com.example.discovery.enums.EndpointStatus;
import com.example.discovery.enums.SourceType;

import java.util.ArrayList;
import java.util.List;

public class EndpointResultDto {
    private String rawUrl;
    private String normalizedPath;
    private String method;
    private List<String> methods = new ArrayList<>();
    private EndpointStatus status;
    private SourceType sourceType;
    private int httpStatus;
    private String contentType;
    private double confidence;
    private String bodySnippet;
    private String note;

    public String getRawUrl() { return rawUrl; }
    public void setRawUrl(String rawUrl) { this.rawUrl = rawUrl; }
    public String getNormalizedPath() { return normalizedPath; }
    public void setNormalizedPath(String normalizedPath) { this.normalizedPath = normalizedPath; }
    public String getMethod() { return method; }
    public void setMethod(String method) { this.method = method; }
    public List<String> getMethods() { return methods; }
    public void setMethods(List<String> methods) { this.methods = methods; }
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
}
