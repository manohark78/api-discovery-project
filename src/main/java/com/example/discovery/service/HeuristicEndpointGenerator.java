package com.example.discovery.service;

import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class HeuristicEndpointGenerator {

    public Set<String> generate(String normalizedPath) {
        Set<String> out = new LinkedHashSet<>();
        String p = normalizedPath;
        if (p == null || p.isEmpty()) {
            return out;
        }
        if ("/".equals(p)) {
            return out;
        }

        if (p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }

        if (!p.contains("{id}")) {
            out.add(p + "/{id}");
        }
        if (!p.endsWith("/search")) {
            out.add(p + "/search");
        }
        if (!p.endsWith("/me")) {
            out.add(p + "/me");
        }
        if (!p.endsWith("/count")) {
            out.add(p + "/count");
        }
        if (!p.endsWith("/export")) {
            out.add(p + "/export");
        }
        if (p.matches(".*/[^/]+$")) {
            String parent = p.substring(0, p.lastIndexOf('/'));
            if (!parent.isEmpty()) {
                out.add(parent + "/list");
                out.add(parent + "/details");
            }
        }
        return out;
    }
}
