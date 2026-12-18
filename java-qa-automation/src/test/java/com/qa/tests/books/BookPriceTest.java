package com.qa.tests.books;

import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.assertions.BookAssertions;
import com.qa.extensions.FrameworkComponentsExtension;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedClass;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(FrameworkComponentsExtension.class)
@ParameterizedClass(name = "[{index}] Book price: {0}")
@ValueSource(strings = {"0.01", "35.50", "999.99"})
class BookPriceTest {

    private final BigDecimal price;
    private final FrameworkComponents app;

    BookPriceTest(String price, FrameworkComponents app) {
        this.price = new BigDecimal(price);
        this.app = app;
    }

    @Test
    void shouldPreservePrice() {
        var request = BookData.valid(price);
        var created = app.bookWorkflow().createValidBook(request);

        try {
            BookAssertions.matches(app.bookWorkflow().retrieve(created.id()), request);
        } finally {
            app.books().deleteBook(created.id()).then().statusCode(204);
        }
    }

    @Test
    void shouldListCreatedBook() {
        var created = app.bookWorkflow().createValidBook(BookData.valid(price));

        try {
            var ids = app.books()
                    .getBooks()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("id", Long.class);

            assertTrue(ids.contains(created.id()), "Created book should be present in list");
        } finally {
            app.books().deleteBook(created.id()).then().statusCode(204);
        }
    }
}
