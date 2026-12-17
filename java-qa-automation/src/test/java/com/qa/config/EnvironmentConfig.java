package com.qa.config;

import java.net.URI;

public record EnvironmentConfig(
        String environment,
        String baseUrl,
        int connectionTimeout,
        int readTimeout
) {
    public EnvironmentConfig {
        if (environment == null || environment.isBlank()) {
            throw new IllegalArgumentException("Environment name must not be blank");
        }

        URI uri = URI.create(baseUrl);
        if (!(
                "http".equals(uri.getScheme()) || "https".equals(uri.getScheme())) ||
                uri.getHost() == null ||
                uri.getUserInfo() != null ||
                uri.getQuery() != null ||
                uri.getFragment() != null
        ) {
            throw new IllegalArgumentException("Invalid HTTP base URL: " + baseUrl);
        }

        if (connectionTimeout <= 0 || readTimeout <= 0) {
            throw new IllegalArgumentException("Timeouts must be positive");
        }

        environment = environment.trim();
        baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
