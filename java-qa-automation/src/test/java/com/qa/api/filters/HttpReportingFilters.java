package com.qa.api.filters;

import io.qameta.allure.Allure;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.Filter;
import io.restassured.filter.FilterContext;
import io.restassured.response.Response;
import io.restassured.specification.FilterableRequestSpecification;
import io.restassured.specification.FilterableResponseSpecification;
import java.util.Set;
import java.util.concurrent.TimeUnit;

public final class HttpReportingFilters {

    private static final Set<String> SAFE_ROUTES =
            Set.of("/books", "/books/{id}", "/invoices", "/invoices/{id}", "/jobs/42");

    private HttpReportingFilters() {}

    public static Filter create() {
        if (Boolean.getBoolean("api.reporting.full")) {
            return fullReporting();
        }

        return HttpReportingFilters::summaryReporting;
    }

    private static Filter fullReporting() {
        return new AllureRestAssured()
                .configureHttpExchange(
                        exchange ->
                                exchange.redactHeader("Authorization")
                                        .redactHeader("Proxy-Authorization")
                                        .redactHeader("X-Api-Key")
                                        .redactHeader("Cookie")
                                        .redactHeader("Set-Cookie")
                                        .redactCookie("SESSION")
                                        .redactCookie("JSESSIONID")
                                        .setMaxBodySize(64 * 1024));
    }

    private static Response summaryReporting(
            FilterableRequestSpecification request,
            FilterableResponseSpecification responseSpec,
            FilterContext context) {

        String method = request.getMethod();
        String path = request.getUserDefinedPath();

        String route = path != null && SAFE_ROUTES.contains(path) ? path : "[route omitted]";

        long start = System.nanoTime();

        Response response = context.next(request, responseSpec);

        long duration = TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start);

        String summary =
                """
                Method: %s
                Endpoint: %s
                Status: %d
                Duration: %d ms
                """
                        .formatted(method, route, response.getStatusCode(), duration);

        Allure.attachment("HTTP " + method + " " + route, "text/plain", summary);

        return response;
    }
}
