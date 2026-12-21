package com.qa.support;

import com.qa.core.cleanup.CleanupRegistry;
import com.qa.core.config.ConfigLoader;
import com.qa.ui.browser.BrowserSession;
import com.qa.ui.pages.BookstorePage;

public final class UiScenarioComponents {

    private final BrowserSession browser;

    private BookstorePage bookstore;

    public UiScenarioComponents(CleanupRegistry cleanup) {
        this.browser = new BrowserSession(cleanup, ConfigLoader.load().ui());
    }

    public BrowserSession browser() {
        return browser;
    }

    public BookstorePage bookstore() {
        if (bookstore == null) {
            bookstore = new BookstorePage(browser.page());
        }

        return bookstore;
    }
}
