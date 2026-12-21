package com.qa.api.workflows;

import com.qa.api.clients.BookClient;
import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;
import com.qa.api.specifications.ResponseSpecs;

public final class BookWorkflow {

    private final BookClient client;

    public BookWorkflow(BookClient client) {
        this.client = client;
    }

    public BookResponse createValidBook(BookRequest input) {
        return client.createBook(input)
                .then()
                .spec(ResponseSpecs.json(201))
                .extract()
                .as(BookResponse.class);
    }

    public BookResponse retrieve(long id) {
        return client.getBook(id)
                .then()
                .spec(ResponseSpecs.json(200))
                .extract()
                .as(BookResponse.class);
    }
}
