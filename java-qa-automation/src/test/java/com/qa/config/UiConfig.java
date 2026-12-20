package com.qa.config;

import java.util.Objects;

public record UiConfig(
        String baseUrl,
        BrowserEngine browser,
        boolean headless,
        int timeout,
        int viewportWidth,
        int viewportHeight) {

    public UiConfig {

        baseUrl = EnvironmentConfig.normalizeBaseUrl(baseUrl);

        Objects.requireNonNull(browser, "Browser must not be null");

        if (timeout <= 0) {
            throw new IllegalArgumentException("UI timeout must be positive");
        }

        if (viewportWidth <= 0 || viewportHeight <= 0) {
            throw new IllegalArgumentException("Viewport dimensions must be positive");
        }
    }

    public enum BrowserEngine {
        CHROMIUM,
        FIREFOX,
        WEBKIT
    }
}
