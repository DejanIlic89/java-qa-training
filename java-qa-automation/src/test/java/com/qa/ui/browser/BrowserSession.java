package com.qa.ui.browser;

import com.microsoft.playwright.Browser;
import com.microsoft.playwright.BrowserContext;
import com.microsoft.playwright.BrowserType;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Playwright;
import com.qa.cleanup.CleanupRegistry;
import com.qa.config.UiConfig;

public final class BrowserSession {

    private final CleanupRegistry cleanup;
    private final UiConfig config;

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

        BrowserContext context =
                browser.newContext(
                        new Browser.NewContextOptions()
                                .setViewportSize(config.viewportWidth(), config.viewportHeight()));

        cleanup.register("Close browser context", context::close);

        context.setDefaultTimeout(config.timeout());

        context.setDefaultNavigationTimeout(config.timeout());

        page = context.newPage();
    }
}
