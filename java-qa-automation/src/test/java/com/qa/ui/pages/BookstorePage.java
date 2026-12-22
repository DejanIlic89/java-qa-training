package com.qa.ui.pages;

import com.microsoft.playwright.Locator;
import com.microsoft.playwright.Page;
import com.microsoft.playwright.Response;
import com.microsoft.playwright.options.AriaRole;
import com.qa.api.models.request.BookRequest;
import java.net.URI;

public final class BookstorePage {

    private final Page page;

    private final Locator titleInput;
    private final Locator authorInput;
    private final Locator priceInput;
    private final Locator addBookButton;
    private final Locator refreshButton;
    private final Locator booksTable;
    private final Locator statusMessage;

    public BookstorePage(Page page) {
        this.page = page;

        this.titleInput = page.getByLabel("Title");

        this.authorInput = page.getByLabel("Author");

        this.priceInput = page.getByLabel("Price");

        this.addBookButton =
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Add book").setExact(true));

        this.refreshButton =
                page.getByRole(
                        AriaRole.BUTTON,
                        new Page.GetByRoleOptions().setName("Refresh books").setExact(true));

        this.booksTable =
                page.getByRole(AriaRole.TABLE, new Page.GetByRoleOptions().setName("Books"));

        this.statusMessage = page.getByRole(AriaRole.STATUS);
    }

    public BookstorePage open() {
        // Relative to the BrowserContext baseURL, without a leading slash to keep a path prefix.
        page.navigate("bookstore/index.html");
        return this;
    }

    public Response addBook(BookRequest request) {
        titleInput.fill(request.title());
        authorInput.fill(request.author());
        priceInput.fill(request.price().toPlainString());

        return page.waitForResponse(
                response ->
                        "POST".equals(response.request().method())
                                && URI.create(response.url()).getPath().endsWith("/books"),
                addBookButton::click);
    }

    public void refreshBooks() {
        refreshButton.click();
    }

    public Locator bookRow(long id) {
        return booksTable.getByTestId("book-row-" + id);
    }

    public Locator statusMessage() {
        return statusMessage;
    }

    public Locator booksTable() {
        return booksTable;
    }
}
