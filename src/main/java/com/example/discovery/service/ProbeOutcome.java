package com.example.discovery.service;

public class ProbeOutcome {
    private final String rawUrl;
    private final String normalizedPath;
    private final String method;
    private final int httpStatus;
    private final String contentType;
    private final String bodySnippet;
    private final boolean loginLike;
    private final String note;

    public ProbeOutcome(String rawUrl, String normalizedPath, String method, int httpStatus, String contentType, String bodySnippet, boolean loginLike, String note) {
        this.rawUrl = rawUrl;
        this.normalizedPath = normalizedPath;
        this.method = method;
        this.httpStatus = httpStatus;
        this.contentType = contentType;
        this.bodySnippet = bodySnippet;
        this.loginLike = loginLike;
        this.note = note;
    }

    public String getRawUrl() { return rawUrl; }
    public String getNormalizedPath() { return normalizedPath; }
    public String getMethod() { return method; }
    public int getHttpStatus() { return httpStatus; }
    public String getContentType() { return contentType; }
    public String getBodySnippet() { return bodySnippet; }
    public boolean isLoginLike() { return loginLike; }
    public String getNote() { return note; }
}
