package com.qa.ui.browser;

import com.microsoft.playwright.*;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.core.config.UiConfig;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.UUID;

public final class BrowserSession {

    private final CleanupRegistry cleanup;
    private final UiConfig config;
    private Tracing tracing;
    private boolean tracingActive;
    private Video video;

    private Page page;

    public BrowserSession(CleanupRegistry cleanup, UiConfig config) {
        this.cleanup = cleanup;
        this.config = config;
    }

    public Page page() {

        if (page == null) {
            initialize();
        }

        return page;
    }

    public UiConfig config() {
        return config;
    }

    private void initialize() {

        Playwright playwright = Playwright.create();

        cleanup.register("Close Playwright", playwright::close);

        BrowserType browserType =
                switch (config.browser()) {
                    case CHROMIUM -> playwright.chromium();
                    case FIREFOX -> playwright.firefox();
                    case WEBKIT -> playwright.webkit();
                };

        Browser browser =
                browserType.launch(new BrowserType.LaunchOptions().setHeadless(config.headless()));

        cleanup.register("Close browser", browser::close);

        Browser.NewContextOptions options =
                new Browser.NewContextOptions()
                        // Trailing slash keeps a path prefix (http://host/app/) when relative
                        // URLs such as "bookstore/index.html" are resolved.
                        .setBaseURL(config.baseUrl() + "/")
                        .setViewportSize(config.viewportWidth(), config.viewportHeight());

        if (config.videoEnabled()) {
            options.setRecordVideoDir(Path.of("target", "playwright-videos", "raw"));

            options.setRecordVideoSize(config.viewportWidth(), config.viewportHeight());

            cleanup.register("Delete raw Playwright video", this::discardRawVideo);
        }

        BrowserContext context = browser.newContext(options);

        cleanup.register("Close browser context", context::close);

        context.setDefaultTimeout(config.timeout());
        context.setDefaultNavigationTimeout(config.timeout());

        startTracing(context);

        page = context.newPage();

        if (config.videoEnabled()) {
            video = page.video();
        }
    }

    public Optional<byte[]> screenshotIfAvailable() {

        if (page == null || page.isClosed()) {
            return Optional.empty();
        }

        byte[] screenshot =
                page.screenshot(new Page.ScreenshotOptions().setFullPage(true).setTimeout(5000));

        return Optional.of(screenshot);
    }

    private void startTracing(BrowserContext context) {

        tracing = context.tracing();

        tracing.start(
                new Tracing.StartOptions()
                        .setScreenshots(true)
                        .setSnapshots(true)
                        .setSources(true));

        tracingActive = true;

        cleanup.register("Discard unused Playwright trace", this::discardTrace);
    }

    public Optional<Path> saveTraceIfAvailable() throws IOException {

        if (!tracingActive) {
            return Optional.empty();
        }

        Path directory = Path.of("target", "playwright-traces");

        Files.createDirectories(directory);

        Path traceFile = directory.resolve("trace-" + UUID.randomUUID() + ".zip");

        tracingActive = false;

        tracing.stop(new Tracing.StopOptions().setPath(traceFile));

        return Optional.of(traceFile);
    }

    private void discardTrace() {

        if (!tracingActive) {
            return;
        }

        tracingActive = false;

        try {
            tracing.stop();
        } catch (RuntimeException e) {
            System.err.println("Could not discard Playwright trace: " + e.getMessage());
        }
    }

    public Optional<Path> saveVideoIfAvailable() throws IOException {

        if (page == null || video == null) {
            return Optional.empty();
        }

        Path directory = Path.of("target", "playwright-videos", "failed");

        Files.createDirectories(directory);

        Path videoFile = directory.resolve("video-" + UUID.randomUUID() + ".webm");

        if (!page.isClosed()) {
            page.close();
        }

        video.saveAs(videoFile);

        return Optional.of(videoFile);
    }

    private void discardRawVideo() {
        if (video == null || page == null || !page.isClosed()) {
            return;
        }

        video.delete();
    }
}
