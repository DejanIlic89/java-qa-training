package com.qa.tests.books;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

import com.qa.assertions.BookAssertions;
import com.qa.models.request.BookRequest;
import com.qa.models.response.BookResponse;
import com.qa.specifications.ResponseSpecs;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import java.math.BigDecimal;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class BookApiTest {

    private final FrameworkComponents app = new FrameworkComponents();

    @Test(groups = "smoke")
    public void shouldCreateAndRetrieveBook() {
        BookRequest request = BookData.valid();
        BookResponse created = app.bookWorkflow().createValidBook(request);
        try {
            BookAssertions.matches(created, request);
            BookResponse retrieved = app.books()
                    .getBook(created.id())
                    .then()
                    .spec(ResponseSpecs.json(200))
                    .body(matchesJsonSchemaInClasspath("schemas/book.json"))
                    .extract()
                    .as(BookResponse.class);

            assertEquals(retrieved.id(), created.id());
            BookAssertions.matches(retrieved, request);
            assertTrue(app.books()
                    .getBooks()
                    .then()
                    .statusCode(200)
                    .extract()
                    .jsonPath()
                    .getList("id", Long.class)
                    .contains(created.id()));
        } finally {
            app.books().deleteBook(created.id()).then().statusCode(204);
        }
    }

    @Test
    public void shouldReturnNotFound() {
        app.books().getBook(-1).then().statusCode(404);
    }

    @DataProvider(name = "invalidBooks", parallel = true)
    public Object[][] invalidBooks() {
        return new Object[][] {
            {new BookRequest("", "Author", BigDecimal.ONE), 400},
            {new BookRequest("Title", "", BigDecimal.ONE), 400},
            {BookData.valid(BigDecimal.ZERO), 400},
            {BookData.valid(new BigDecimal("-1")), 400}
        };
    }

    @Test(dataProvider = "invalidBooks")
    public void shouldRejectInvalidBook(BookRequest input, int status) {
        app.books().createBook(input).then().statusCode(status);
    }
}
