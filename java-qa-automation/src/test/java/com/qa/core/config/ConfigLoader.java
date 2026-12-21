package com.qa.core.config;

import com.qa.core.config.UiConfig.BrowserEngine;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Properties;

public final class ConfigLoader {

    private ConfigLoader() {}

    public static EnvironmentConfig load() {

        String env = first(System.getProperty("env"), System.getenv("TEST_ENV"), "local");

        if (!env.matches("[a-zA-Z0-9_-]+")) {
            throw new IllegalArgumentException("Invalid environment name");
        }

        Properties properties = loadProperties(env);

        String apiBaseUrl =
                first(
                        System.getProperty("baseUrl"),
                        System.getenv("API_BASE_URL"),
                        properties.getProperty("base.url"));

        if (apiBaseUrl == null) {
            throw new IllegalStateException("Set API_BASE_URL or -DbaseUrl");
        }

        int connectionTimeout =
                Integer.parseInt(
                        first(
                                System.getProperty("connectionTimeout"),
                                System.getenv("API_CONNECTION_TIMEOUT"),
                                properties.getProperty("connection.timeout"),
                                "5000"));

        int readTimeout =
                Integer.parseInt(
                        first(
                                System.getProperty("readTimeout"),
                                System.getenv("API_READ_TIMEOUT"),
                                properties.getProperty("read.timeout"),
                                "10000"));

        UiConfig uiConfig = loadUiConfig(properties, apiBaseUrl);

        return new EnvironmentConfig(env, apiBaseUrl, connectionTimeout, readTimeout, uiConfig);
    }

    private static UiConfig loadUiConfig(Properties properties, String apiBaseUrl) {

        String baseUrl =
                first(
                        System.getProperty("ui.baseUrl"),
                        System.getenv("UI_BASE_URL"),
                        properties.getProperty("ui.base.url"),
                        apiBaseUrl);

        String browser =
                first(
                        System.getProperty("ui.browser"),
                        System.getenv("UI_BROWSER"),
                        properties.getProperty("ui.browser"),
                        "chromium");

        boolean headless =
                parseBoolean(
                        first(
                                System.getProperty("ui.headless"),
                                System.getenv("UI_HEADLESS"),
                                properties.getProperty("ui.headless"),
                                "true"));

        int timeout =
                Integer.parseInt(
                        first(
                                System.getProperty("ui.timeout"),
                                System.getenv("UI_TIMEOUT"),
                                properties.getProperty("ui.timeout"),
                                "30000"));

        int viewportWidth =
                Integer.parseInt(
                        first(
                                System.getProperty("ui.viewport.width"),
                                System.getenv("UI_VIEWPORT_WIDTH"),
                                properties.getProperty("ui.viewport.width"),
                                "1280"));

        int viewportHeight =
                Integer.parseInt(
                        first(
                                System.getProperty("ui.viewport.height"),
                                System.getenv("UI_VIEWPORT_HEIGHT"),
                                properties.getProperty("ui.viewport.height"),
                                "720"));

        boolean videoEnabled =
                parseBoolean(
                        first(
                                System.getProperty("ui.video.enabled"),
                                System.getenv("UI_VIDEO_ENABLED"),
                                properties.getProperty("ui.video.enabled"),
                                "false"));

        return new UiConfig(
                baseUrl,
                BrowserEngine.valueOf(browser.trim().toUpperCase(Locale.ROOT)),
                headless,
                timeout,
                viewportWidth,
                viewportHeight,
                videoEnabled);
    }

    private static Properties loadProperties(String env) {

        Properties properties = new Properties();

        String path = "config/" + env + ".properties";

        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(path)) {

            if (input == null) {
                throw new IllegalStateException("Missing " + path);
            }

            properties.load(input);

            return properties;

        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static boolean parseBoolean(String value) {

        if ("true".equalsIgnoreCase(value)) {
            return true;
        }

        if ("false".equalsIgnoreCase(value)) {
            return false;
        }

        throw new IllegalArgumentException("Invalid boolean value: " + value);
    }

    private static String first(String... values) {

        for (String value : values) {
            if (value != null && !value.isBlank()) {
                return value;
            }
        }

        return null;
    }
}
