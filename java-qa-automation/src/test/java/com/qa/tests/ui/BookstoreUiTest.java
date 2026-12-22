package com.qa.tests.ui;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.execution.jupiter.annotations.UiTest;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import com.qa.ui.pages.BookstorePage;
import com.qa.ui.pages.UiPages;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@UiTest
public class BookstoreUiTest {

    @Test
    @DisplayName("Book created through API is visible in the bookstore")
    void shouldDisplayBookCreatedThroughApi(
            FrameworkComponents app, UiPages pages, CleanupRegistry cleanup) {

        BookRequest request = BookData.valid();
        BookResponse created = app.bookWorkflow().createValidBook(request);

        cleanup.register(
                "Delete book " + created.id(),
                () -> app.books().deleteBook(created.id()).then().statusCode(204));

        BookstorePage bookstore = pages.bookstore().open();

        assertThat(bookstore.bookRow(created.id())).isVisible();
        assertThat(bookstore.bookRow(created.id())).containsText(request.title());
        assertThat(bookstore.bookRow(created.id())).containsText(request.author());
    }
}
