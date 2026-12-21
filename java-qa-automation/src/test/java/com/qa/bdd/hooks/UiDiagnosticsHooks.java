package com.qa.bdd.hooks;

import com.qa.support.UiScenarioComponents;
import io.cucumber.java.After;
import io.cucumber.java.Scenario;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public final class UiDiagnosticsHooks {

    private final UiScenarioComponents ui;

    public UiDiagnosticsHooks(UiScenarioComponents ui) {
        this.ui = ui;
    }

    @After(value = "@ui", order = 100)
    public void captureFailureDiagnostics(Scenario scenario) {

        if (!scenario.isFailed()) {
            return;
        }

        try {
            ui.browser()
                    .screenshotIfAvailable()
                    .ifPresent(
                            screenshot ->
                                    scenario.attach(screenshot, "image/png", "Failure screenshot"));
        } catch (RuntimeException e) {
            System.err.println("Could not capture screenshot: " + e.getMessage());
        }

        try {
            Optional<Path> trace = ui.browser().saveTraceIfAvailable();

            if (trace.isPresent()) {
                scenario.attach(
                        Files.readAllBytes(trace.get()), "application/zip", "Playwright trace");
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save Playwright trace: " + e.getMessage());
        }

        try {
            Optional<Path> video = ui.browser().saveVideoIfAvailable();

            if (video.isPresent()) {
                scenario.attach(Files.readAllBytes(video.get()), "video/webm", "Failure video");
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Failed to save Playwright video: " + e.getMessage());
        }
    }
}
