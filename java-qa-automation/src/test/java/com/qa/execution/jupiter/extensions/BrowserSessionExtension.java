package com.qa.execution.jupiter.extensions;

import com.qa.core.cleanup.CleanupRegistry;
import com.qa.core.config.ConfigLoader;
import com.qa.ui.browser.BrowserSession;
import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import org.junit.jupiter.api.extension.AfterEachCallback;
import org.junit.jupiter.api.extension.ExtensionContext;
import org.junit.jupiter.api.extension.ParameterContext;
import org.junit.jupiter.api.extension.ParameterResolver;

public final class BrowserSessionExtension implements ParameterResolver, AfterEachCallback {

    private static final ExtensionContext.Namespace NAMESPACE =
            ExtensionContext.Namespace.create(BrowserSessionExtension.class);

    @Override
    public boolean supportsParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return parameterContext.getParameter().getType() == BrowserSession.class
                && parameterContext.getDeclaringExecutable() instanceof Method
                && extensionContext.getTestMethod().isPresent();
    }

    @Override
    public Object resolveParameter(
            ParameterContext parameterContext, ExtensionContext extensionContext) {

        return getOrCreate(extensionContext);
    }

    // Only for parameter resolution. Teardown (afterEach) must never create a session.
    static BrowserSession getOrCreate(ExtensionContext context) {

        CleanupRegistry cleanup = CleanupRegistryExtension.getOrCreate(context);

        return context.getStore(NAMESPACE)
                .computeIfAbsent(
                        BrowserSession.class,
                        key -> new BrowserSession(cleanup, ConfigLoader.load().ui()),
                        BrowserSession.class);
    }

    @Override
    public void afterEach(ExtensionContext context) {

        if (context.getExecutionException().isEmpty()) {
            return;
        }

        BrowserSession browser =
                context.getStore(NAMESPACE).get(BrowserSession.class, BrowserSession.class);

        if (browser == null) {
            return;
        }

        try {
            browser.screenshotIfAvailable()
                    .ifPresent(
                            screenshot ->
                                    Allure.attachment(
                                            "Failure screenshot",
                                            "image/png",
                                            new ByteArrayInputStream(screenshot),
                                            AttachmentOptions.withFileExtension(".png")));
        } catch (RuntimeException e) {
            System.err.println("Could not capture failure screenshot: " + e.getMessage());
        }

        try {
            Optional<Path> trace = browser.saveTraceIfAvailable();

            if (trace.isPresent()) {
                try (InputStream input = Files.newInputStream(trace.get())) {

                    Allure.attachment(
                            "Playwright trace",
                            "application/zip",
                            input,
                            AttachmentOptions.withFileExtension(".zip"));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Could not save Playwright trace: " + e.getMessage());
        }

        try {
            Optional<Path> video = browser.saveVideoIfAvailable();

            if (video.isPresent()) {
                try (InputStream input = Files.newInputStream(video.get())) {

                    Allure.attachment(
                            "Failure video",
                            "video/webm",
                            input,
                            AttachmentOptions.withFileExtension(".webm"));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Failed to save Playwright video: " + e.getMessage());
        }
    }
}
