package com.qa.services;

import com.qa.clients.BookClient;
import com.qa.models.request.BookRequest;
import com.qa.models.response.BookResponse;
import com.qa.specifications.ResponseSpecs;

public final class BookWorkflow {

    private final BookClient client;

    public BookWorkflow(BookClient client) {
        this.client = client;
    }

    public BookResponse createValidBook(BookRequest input) {
        return client
                .createBook(input)
                .then()
                .spec(ResponseSpecs.json(201))
                .extract()
                .as(BookResponse.class);
    }

    public BookResponse retrieve(long id) {
        return client
                .getBook(id)
                .then()
                .spec(ResponseSpecs.json(200))
                .extract()
                .as(BookResponse.class);
    }
}
