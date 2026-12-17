package com.qa.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Properties;

public final class ConfigLoader {

    private ConfigLoader() {}

    public static EnvironmentConfig load() {
        String env = first(System.getProperty("env"), System.getenv("TEST_ENV"), "local");

        if (!env.matches("[a-zA-Z0-9_-]+")) throw new IllegalArgumentException("Invalid environment name");

        Properties p = new Properties();
        String path = "config/" + env + ".properties";

        try (InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream(path)) {
            if (input == null) throw new IllegalStateException("Missing " + path);
            p.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }

        String url = first(System.getProperty("baseUrl"), System.getenv("API_BASE_URL"), p.getProperty("base.url"));

        if (url == null) throw new IllegalStateException("Set API_BASE_URL or -DbaseUrl");

        return new EnvironmentConfig(
                env,
                url,
                Integer.parseInt(first(
                        System.getProperty("connectionTimeout"),
                        System.getenv("API_CONNECTION_TIMEOUT"),
                        p.getProperty("connection.timeout"),
                        "5000")),
                Integer.parseInt(first(
                        System.getProperty("readTimeout"),
                        System.getenv("API_READ_TIMEOUT"),
                        p.getProperty("read.timeout"),
                        "10000")));
    }

    private static String first(String... values) {
        for (String value : values) if (value != null && !value.isBlank()) return value;
        return null;
    }
}
