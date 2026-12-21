package com.qa.bdd.steps;

import static com.microsoft.playwright.assertions.PlaywrightAssertions.assertThat;

import com.microsoft.playwright.Locator;
import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.bdd.context.ScenarioContext;
import com.qa.support.UiScenarioComponents;
import io.cucumber.java.en.Then;

public final class BookstoreUiAssertionSteps {

    private final UiScenarioComponents ui;
    private final ScenarioContext context;

    public BookstoreUiAssertionSteps(UiScenarioComponents ui, ScenarioContext context) {

        this.ui = ui;
        this.context = context;
    }

    @Then("the books table is displayed")
    public void verifyBooksTable() {
        assertThat(ui.bookstore().booksTable()).isVisible();
    }

    @Then("the added book is displayed in the books table")
    public void verifyCreatedBook() {
        BookRequest request = context.bookRequest();
        BookResponse created = context.createdBook();

        Locator row = ui.bookstore().bookRow(created.id());

        assertThat(row).isVisible();
        assertThat(row).containsText(request.title());
        assertThat(row).containsText(request.author());
    }
}
