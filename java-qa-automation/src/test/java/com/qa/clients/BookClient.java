package com.qa.clients;

import com.qa.models.request.BookRequest;
import com.qa.specifications.RequestSpecFactory;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import static io.restassured.RestAssured.given;

public final class BookClient {

    private final RequestSpecFactory factory;

    public BookClient(RequestSpecFactory factory) {
        this.factory = factory;
    }

    public Response getBooks() {
        return given()
                .spec(factory.create())
                .get("/books");
    }

    public Response getBook(long id) {
        return given()
                .spec(factory.create())
                .pathParam("id", id)
                .get("/books/{id}");
    }

    public Response createBook(BookRequest book) {
        return given()
                .spec(factory.create())
                .contentType(ContentType.JSON)
                .body(book)
                .post("/books");
    }

    public Response deleteBook(long id) {
        return given()
                .spec(factory.create())
                .pathParam("id", id)
                .delete("/books/{id}");
    }
}
