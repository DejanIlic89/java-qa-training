package com.qa.tests.api.books;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.api.assertions.BookAssertions;
import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import java.math.BigDecimal;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("api")
@Tag("books")
@ParameterizedClass
@ValueSource(strings = {"0.01", "35.50", "999.99"})
@ExtendWith({FrameworkComponentsExtension.class, CleanupRegistryExtension.class})
public class BookPriceTest {

    private final BigDecimal price;
    private final FrameworkComponents app;

    public BookPriceTest(String price, FrameworkComponents app) {
        this.price = new BigDecimal(price);
        this.app = app;
    }

    @Test
    void shouldPreservePrice(CleanupRegistry cleanup) {
        BookRequest request = BookData.valid(price);

        BookResponse created = app.bookWorkflow().createValidBook(request);

        cleanup.register(
                "Delete book " + created.id(),
                () -> app.books().deleteBook(created.id()).then().statusCode(204));

        BookResponse retrieved = app.bookWorkflow().retrieve(created.id());

        BookAssertions.matches(retrieved, request);
    }

    @Test
    void shouldListCreatedBook(CleanupRegistry cleanup) {
        BookResponse created = app.bookWorkflow().createValidBook(BookData.valid(price));

        cleanup.register(
                "Delete book " + created.id(),
                () -> app.books().deleteBook(created.id()).then().statusCode(204));

        assertTrue(
                app.books()
                        .getBooks()
                        .then()
                        .statusCode(200)
                        .extract()
                        .jsonPath()
                        .getList("id", Long.class)
                        .contains(created.id()));
    }
}
