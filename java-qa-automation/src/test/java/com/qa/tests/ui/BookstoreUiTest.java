package com.qa.tests.ui;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.execution.jupiter.extensions.BrowserSessionExtension;
import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import com.qa.ui.browser.BrowserSession;
import com.qa.ui.pages.BookstorePage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

@Tag("ui")
@ExtendWith({
    FrameworkComponentsExtension.class,
    CleanupRegistryExtension.class,
    BrowserSessionExtension.class
})
public class BookstoreUiTest {

    private final FrameworkComponents app;

    public BookstoreUiTest(FrameworkComponents app) {
        this.app = app;
    }

    @Test
    @DisplayName("Book created through API is visible in the bookstore")
    void shouldDisplayBookCreatedThroughApi(BrowserSession browser, CleanupRegistry cleanup) {

        BookRequest request = BookData.valid();

        BookResponse created = app.bookWorkflow().createValidBook(request);

        cleanup.register(
                "Delete book " + created.id(),
                () -> app.books().deleteBook(created.id()).then().statusCode(204));

        BookstorePage bookstore = new BookstorePage(browser.page());

        bookstore.open(browser.config().baseUrl());

        assertThat(bookstore.bookRow(created.id())).isVisible();

        assertThat(bookstore.bookRow(created.id())).containsText(request.title());

        assertThat(bookstore.bookRow(created.id())).containsText(request.author());
    }
}
