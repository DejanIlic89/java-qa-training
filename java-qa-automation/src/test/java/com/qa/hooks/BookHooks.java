package com.qa.hooks;

import com.qa.context.ScenarioContext;
import io.cucumber.java.After;

public class BookHooks {

    private final ScenarioContext context;

    public BookHooks(ScenarioContext context) {
        this.context = context;
    }

    @After
    public void cleanup() {
        if (context.created != null)
            context.app.books()
                    .deleteBook(context.created.id())
                    .then()
                    .statusCode(204);
    }

}
