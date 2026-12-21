package com.qa.bdd.steps;

import com.qa.api.models.response.BookResponse;
import com.qa.bdd.context.ScenarioContext;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.BookData;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import java.math.BigDecimal;

public class BookSteps {

    private final ScenarioContext context;
    private final FrameworkComponents app;
    private final CleanupRegistry cleanup;

    public BookSteps(ScenarioContext context, FrameworkComponents app, CleanupRegistry cleanup) {
        this.context = context;
        this.app = app;
        this.cleanup = cleanup;
    }

    @Given("a valid book")
    public void validBook() {
        context.setBookRequest(BookData.valid());
    }

    @Given("a valid book with price {string}")
    public void aValidBookWithPrice(String price) {
        context.setBookRequest(BookData.valid(new BigDecimal(price)));
    }

    @When("the book is added to the bookstore")
    public void createBook() {
        BookResponse created = app.bookWorkflow().createValidBook(context.bookRequest());

        long bookId = created.id();

        cleanup.register(
                "Delete book " + bookId,
                () -> app.books().deleteBook(bookId).then().statusCode(204));

        context.setCreatedBook(created);
    }
}
