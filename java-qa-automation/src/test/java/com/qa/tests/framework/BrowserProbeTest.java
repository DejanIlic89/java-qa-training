package com.qa.tests.framework;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.microsoft.playwright.Page;
import com.qa.execution.jupiter.annotations.UiTest;
import com.qa.ui.browser.BrowserSession;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@UiTest
public class BrowserProbeTest {

    @ParameterizedTest
    @ValueSource(strings = {"Bookstore", "Invoice management"})
    void shouldLaunchIsolatedBrowser(
            String heading, BrowserSession browser, BrowserSession sameBrowser) {

        assertSame(browser, sameBrowser);

        Page page = browser.page();

        page.setContent("<h1>" + heading + "</h1>");

        assertThat(page.locator("h1")).hasText(heading);

        assertSame(page, sameBrowser.page());

        System.out.printf(
                "Thread: %s | Session: %d | Page: %d%n",
                Thread.currentThread().getName(),
                System.identityHashCode(browser),
                System.identityHashCode(page));
    }
}
