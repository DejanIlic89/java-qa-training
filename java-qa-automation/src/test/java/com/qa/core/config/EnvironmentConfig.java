package com.qa.core.config;

import java.net.URI;
import java.util.Objects;

public record EnvironmentConfig(
        String environment, String baseUrl, int connectionTimeout, int readTimeout, UiConfig ui) {

    public EnvironmentConfig(
            String environment, String baseUrl, int connectionTimeout, int readTimeout) {

        this(
                environment,
                baseUrl,
                connectionTimeout,
                readTimeout,
                new UiConfig(baseUrl, UiConfig.BrowserEngine.CHROMIUM, true, 30000, 1280, 720));
    }

    public EnvironmentConfig {

        if (environment == null || environment.isBlank()) {
            throw new IllegalArgumentException("Environment name must not be blank");
        }

        if (connectionTimeout <= 0 || readTimeout <= 0) {
            throw new IllegalArgumentException("Timeouts must be positive");
        }

        Objects.requireNonNull(ui, "UI config must not be null");

        environment = environment.trim();
        baseUrl = normalizeBaseUrl(baseUrl);
    }

    static String normalizeBaseUrl(String baseUrl) {

        if (baseUrl == null || baseUrl.isBlank()) {
            throw new IllegalArgumentException("Base URL must not be blank");
        }

        URI uri = URI.create(baseUrl);

        if (!("http".equals(uri.getScheme()) || "https".equals(uri.getScheme()))
                || uri.getHost() == null
                || uri.getUserInfo() != null
                || uri.getQuery() != null
                || uri.getFragment() != null) {

            throw new IllegalArgumentException("Invalid HTTP base URL");
        }

        return baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    }
}
