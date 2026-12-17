package com.qa.clients;

import com.qa.models.request.InvoiceRequest;
import com.qa.specifications.RequestSpecFactory;
import io.restassured.http.ContentType;
import io.restassured.response.Response;

import java.util.Map;

import static io.restassured.RestAssured.given;

public final class InvoiceClient {

    private final RequestSpecFactory factory;

    public InvoiceClient(RequestSpecFactory factory) {
        this.factory = factory;
    }

    public Response create(InvoiceRequest invoice) {
        return given()
                .spec(factory.create())
                .contentType(ContentType.JSON)
                .body(invoice)
                .post("/invoices");
    }

    public Response get(long id) {
        return given()
                .spec(factory.create())
                .pathParam("id", id)
                .get("/invoices/{id}");
    }

    public Response patch(long id, Map<String, Object> patch) {
        return given()
                .spec(factory.create())
                .contentType(ContentType.JSON)
                .pathParam("id", id)
                .body(patch)
                .patch("/invoices/{id}");
    }

    public Response delete(long id) {
        return given()
                .spec(factory.create())
                .pathParam("id", id)
                .delete("/invoices/{id}");
    }
}
