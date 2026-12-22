package com.qa.ui.pages;

import com.qa.ui.browser.BrowserSession;

/**
 * Creates Page Objects lazily on top of the session's Page. One instance belongs to exactly one
 * test or scenario, so it is never shared across threads. The browser is only started when a page
 * object is requested for the first time.
 */
public final class UiPages {

    private final BrowserSession browser;

    private BookstorePage bookstore;

    public UiPages(BrowserSession browser) {
        this.browser = browser;
    }

    public BookstorePage bookstore() {
        if (bookstore == null) {
            bookstore = new BookstorePage(browser.page());
        }

        return bookstore;
    }
}
