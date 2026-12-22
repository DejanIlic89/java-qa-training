package com.qa.support;

import com.qa.core.cleanup.CleanupRegistry;
import com.qa.core.config.ConfigLoader;
import com.qa.ui.browser.BrowserSession;
import com.qa.ui.pages.BookstorePage;
import com.qa.ui.pages.UiPages;

public final class UiScenarioComponents {

    private final BrowserSession browser;

    private final UiPages pages;

    public UiScenarioComponents(CleanupRegistry cleanup) {
        this.browser = new BrowserSession(cleanup, ConfigLoader.load().ui());
        this.pages = new UiPages(browser);
    }

    public BrowserSession browser() {
        return browser;
    }

    public BookstorePage bookstore() {
        return pages.bookstore();
    }
}
