package com.qa.execution.platform.reporting;

import com.qa.core.config.ConfigLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import org.junit.platform.engine.ConfigurationParameters;
import org.junit.platform.launcher.TestExecutionListener;
import org.junit.platform.launcher.TestPlan;

public final class AllureEnvironmentListener implements TestExecutionListener {

    @Override
    public void testPlanExecutionFinished(TestPlan testPlan) {

        ConfigurationParameters config = testPlan.getConfigurationParameters();

        Properties properties = new Properties();

        properties.setProperty("API_Environment", apiEnvironment());
        properties.setProperty("Java", System.getProperty("java.version"));
        properties.setProperty("OS", System.getProperty("os.name"));
        properties.setProperty("Architecture", System.getProperty("os.arch"));

        addExecutionSettings(properties, config, "Jupiter", "junit.jupiter");
        addExecutionSettings(properties, config, "Cucumber", "cucumber");

        properties.setProperty(
                "HTTP_Reporting", Boolean.getBoolean("api.reporting.full") ? "full" : "summary");

        Path resultsDirectory =
                Path.of(System.getProperty("allure.results.directory", "target/allure-results"));

        try {
            Files.createDirectories(resultsDirectory);

            try (var output =
                    Files.newOutputStream(resultsDirectory.resolve("environment.properties"))) {
                properties.store(output, "Test run environment");
            }

        } catch (IOException e) {
            System.getLogger(getClass().getName())
                    .log(
                            System.Logger.Level.WARNING,
                            "Could not write Allure environment metadata",
                            e);
        }
    }

    private static void addExecutionSettings(
            Properties properties, ConfigurationParameters config, String engine, String prefix) {

        String parallelPrefix = prefix + ".execution.parallel.";

        boolean parallel = config.getBoolean(parallelPrefix + "enabled").orElse(false);

        String workers =
                parallel
                        ? config.get(parallelPrefix + "config.fixed.parallelism")
                                .orElse("not specified")
                        : "1";

        properties.setProperty(engine + "_Parallel", Boolean.toString(parallel));
        properties.setProperty(engine + "_Workers", workers);
    }

    private static String apiEnvironment() {
        try {
            return ConfigLoader.load().environment();
        } catch (RuntimeException e) {
            return "unavailable";
        }
    }
}
