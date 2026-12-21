package com.qa.bdd.steps;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qa.api.assertions.BookAssertions;
import com.qa.api.models.response.BookResponse;
import com.qa.bdd.context.ScenarioContext;
import com.qa.support.FrameworkComponents;
import io.cucumber.java.en.Then;

public class BookAssertionSteps {

    private final ScenarioContext context;
    private final FrameworkComponents app;

    public BookAssertionSteps(ScenarioContext context, FrameworkComponents app) {
        this.context = context;
        this.app = app;
    }

    @Then("the book can be retrieved by its ID")
    public void verify() {
        BookResponse created = context.createdBook();
        BookResponse retrieved = app.bookWorkflow().retrieve(created.id());
        assertEquals(created.id(), retrieved.id());
        BookAssertions.matches(retrieved, context.bookRequest());
    }
}
