package com.qa.tests.api.books;

import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.api.assertions.BookAssertions;
import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.api.specifications.ResponseSpecs;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import io.qameta.allure.Allure;
import io.qameta.allure.Feature;
import java.math.BigDecimal;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

@Tag("api")
@Tag("books")
@Feature("Book management")
@ExtendWith({FrameworkComponentsExtension.class, CleanupRegistryExtension.class})
public class BookApiTest {

    private final FrameworkComponents app;

    public BookApiTest(FrameworkComponents app) {
        this.app = app;
    }

    @Test
    @Tag("smoke")
    @DisplayName("Create and retrieve a book")
    void shouldCreateAndRetrieveBook(CleanupRegistry cleanup) {
        BookRequest request = BookData.valid();

        BookResponse created = app.bookWorkflow().createValidBook(request);

        cleanup.register(
                "Delete book " + created.id(),
                () -> app.books().deleteBook(created.id()).then().statusCode(204));

        Allure.step(
                "Verify created book matches request",
                () -> {
                    BookAssertions.matches(created, request);
                });

        BookResponse retrieved =
                app.books()
                        .getBook(created.id())
                        .then()
                        .spec(ResponseSpecs.json(200))
                        .body(matchesJsonSchemaInClasspath("schemas/book.json"))
                        .extract()
                        .as(BookResponse.class);

        assertEquals(created.id(), retrieved.id());

        BookAssertions.matches(retrieved, request);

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

    @Test
    void shouldReturnNotFound() {
        app.books().getBook(-1).then().statusCode(404);
    }

    static Stream<Arguments> invalidBooks() {
        return Stream.of(
                Arguments.of(new BookRequest("", "Author", BigDecimal.ONE), 400),
                Arguments.of(new BookRequest("Title", "", BigDecimal.ONE), 400),
                Arguments.of(BookData.valid(BigDecimal.ZERO), 400),
                Arguments.of(BookData.valid(new BigDecimal("-1")), 400));
    }

    @ParameterizedTest
    @MethodSource("invalidBooks")
    void shouldRejectInvalidBook(BookRequest input, int status) {
        app.books().createBook(input).then().statusCode(status);
    }
}
