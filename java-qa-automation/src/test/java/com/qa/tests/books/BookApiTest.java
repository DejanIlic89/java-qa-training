package com.qa.tests.books;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.assertions.BookAssertions;
import com.qa.extensions.FrameworkComponentsExtension;
import com.qa.models.request.BookRequest;
import com.qa.models.response.BookResponse;
import com.qa.specifications.ResponseSpecs;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@ExtendWith(FrameworkComponentsExtension.class)
class BookApiTest {

    private final FrameworkComponents app;

    BookApiTest(FrameworkComponents app) {
        this.app = app;
    }

    @Test
    @Tag("smoke")
    void shouldCreateAndRetrieveBook() {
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

            assertEquals(created.id(), retrieved.id());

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
    void shouldReturnNotFound() {
        app.books().getBook(-1).then().statusCode(404);
    }

    static Stream<Arguments> invalidBooks() {
        return Stream.of(
                Arguments.of("Empty title", new BookRequest("", "Author", BigDecimal.ONE), 400),
                Arguments.of("Empty author", new BookRequest("Title", "", BigDecimal.ONE), 400),
                Arguments.of("Zero price", BookData.valid(BigDecimal.ZERO), 400),
                Arguments.of("Negative price", BookData.valid(new BigDecimal("-1")), 400));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("invalidBooks")
    void shouldRejectInvalidBook(String description, BookRequest input, int status) {
        app.books().createBook(input).then().statusCode(status);
    }
}
