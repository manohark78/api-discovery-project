package com.example.discovery.service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class RequestExecutor {

    public ProbeOutcome execute(String rawUrl, String normalizedPath, String method, String bearerToken, int timeoutMs) {
        HttpClient client = HttpClient.newBuilder()
                .connectTimeout(Duration.ofMillis(timeoutMs))
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(rawUrl))
                .timeout(Duration.ofMillis(timeoutMs))
                .header("Accept", "application/json, text/plain, */*")
                .header("User-Agent", "ApiDiscoveryProject/1.0")
                .header("Authorization", bearerToken);

        switch (method.toUpperCase()) {
            case "POST":
            case "PUT":
            case "PATCH":
                builder.header("Content-Type", "application/json");
                builder.method(method.toUpperCase(), HttpRequest.BodyPublishers.ofString("{}", StandardCharsets.UTF_8));
                break;
            case "DELETE":
            case "GET":
            case "HEAD":
            default:
                builder.method(method.toUpperCase(), HttpRequest.BodyPublishers.noBody());
                break;
        }

        HttpRequest request = builder.build();
        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            String contentType = response.headers().firstValue("content-type").orElse("");
            String body = response.body() == null ? "" : response.body();
            String snippet = body.length() > 700 ? body.substring(0, 700) : body;
            boolean loginLike = isLoginLike(contentType, snippet);
            return new ProbeOutcome(rawUrl, normalizedPath, method.toUpperCase(), response.statusCode(), contentType, snippet, loginLike, "OK");
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new ProbeOutcome(rawUrl, normalizedPath, method.toUpperCase(), 0, "", "", false, "INTERRUPTED");
        } catch (IOException e) {
            return new ProbeOutcome(rawUrl, normalizedPath, method.toUpperCase(), 0, "", "", false, "IO_ERROR: " + e.getClass().getSimpleName());
        } catch (IllegalArgumentException e) {
            return new ProbeOutcome(rawUrl, normalizedPath, method.toUpperCase(), 0, "", "", false, "BAD_URL");
        }
    }

    private boolean isLoginLike(String contentType, String body) {
        String text = (contentType + " " + body).toLowerCase();
        return text.contains("login") || text.contains("sign in") || text.contains("unauthorized") || text.contains("forbidden");
    }
}
