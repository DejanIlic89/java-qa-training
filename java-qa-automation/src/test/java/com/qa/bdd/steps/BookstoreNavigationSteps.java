package com.qa.bdd.steps;

import com.qa.support.UiScenarioComponents;
import io.cucumber.java.en.Given;

public final class BookstoreNavigationSteps {

    private final UiScenarioComponents ui;

    public BookstoreNavigationSteps(UiScenarioComponents ui) {
        this.ui = ui;
    }

    @Given("the bookstore page is open")
    public void openBookstore() {
        ui.bookstore().open(ui.browser().config().baseUrl());
    }
}
