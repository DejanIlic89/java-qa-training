package com.qa.steps;

import com.qa.context.ScenarioContext;
import com.qa.testdata.BookData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;

public class BookSteps {

    private final ScenarioContext context;

    public BookSteps(ScenarioContext context) {
        this.context = context;
    }

    @Given("a valid book")
    public void validBook() {
        context.request = BookData.valid();
    }

    @When("the book is added to the bookstore")
    public void createBook() {
        context.created = context.app.bookWorkflow().createValidBook(context.request);
    }

}
