package com.qa.bdd.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.playwright.Response;
import com.qa.api.models.response.BookResponse;
import com.qa.bdd.context.ScenarioContext;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.support.FrameworkComponents;
import com.qa.support.UiScenarioComponents;
import io.cucumber.java.en.When;
import java.io.IOException;

public final class BookstoreActionSteps {

    private final UiScenarioComponents ui;
    private final ScenarioContext context;
    private final FrameworkComponents app;
    private final CleanupRegistry cleanup;

    public BookstoreActionSteps(
            UiScenarioComponents ui,
            ScenarioContext context,
            FrameworkComponents app,
            CleanupRegistry cleanup) {

        this.ui = ui;
        this.context = context;
        this.app = app;
        this.cleanup = cleanup;
    }

    @When("the user adds the book through the user interface")
    public void createBookThroughUi() throws IOException {
        Response response = ui.bookstore().addBook(context.bookRequest());

        assertEquals(201, response.status(), response.text());

        BookResponse created = new ObjectMapper().readValue(response.body(), BookResponse.class);

        long bookId = created.id();

        cleanup.register(
                "Delete book " + bookId,
                () -> app.books().deleteBook(bookId).then().statusCode(204));

        context.setCreatedBook(created);
    }
}
