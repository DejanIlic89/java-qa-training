package com.qa.steps;

import static org.testng.Assert.assertEquals;

import com.qa.assertions.BookAssertions;
import com.qa.context.ScenarioContext;
import io.cucumber.java.en.Then;

public class BookAssertionSteps {

    private final ScenarioContext context;

    public BookAssertionSteps(ScenarioContext context) {
        this.context = context;
    }

    @Then("the book can be retrieved by its ID")
    public void verify() {
        var read = context.app.bookWorkflow().retrieve(context.created.id());
        assertEquals(read.id(), context.created.id());
        BookAssertions.matches(read, context.request);
    }
}
