package com.qa.bdd.context;

import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import java.util.Objects;

public class ScenarioContext {

    private BookRequest bookRequest;
    private BookResponse createdBook;

    public void setBookRequest(BookRequest bookRequest) {
        this.bookRequest = Objects.requireNonNull(bookRequest);
    }

    public BookRequest bookRequest() {
        if (bookRequest == null) {
            throw new IllegalStateException("Book request has not been initialized");
        }
        return bookRequest;
    }

    public void setCreatedBook(BookResponse createdBook) {
        this.createdBook = Objects.requireNonNull(createdBook);
    }

    public BookResponse createdBook() {
        if (createdBook == null) {
            throw new IllegalStateException("Book has not been created");
        }
        return createdBook;
    }
}
