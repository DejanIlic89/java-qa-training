package com.qa.tests.books;

import static org.testng.Assert.assertTrue;

import com.qa.assertions.BookAssertions;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import java.math.BigDecimal;
import org.testng.annotations.Test;

public class BookPriceTest {
    private final BigDecimal price;
    private final FrameworkComponents app = new FrameworkComponents();

    public BookPriceTest(BigDecimal price) {
        this.price = price;
    }

    @Test
    public void shouldPreservePrice() {
        var request = BookData.valid(price);
        var created = app.bookWorkflow().createValidBook(request);
        try {
            BookAssertions.matches(app.bookWorkflow().retrieve(created.id()), request);
        } finally {
            app.books().deleteBook(created.id()).then().statusCode(204);
        }
    }

    @Test
    public void shouldListCreatedBook() {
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
