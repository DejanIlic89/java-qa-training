package com.qa.api.specifications;

import com.qa.api.filters.HttpReportingFilters;
import com.qa.core.config.EnvironmentConfig;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.ObjectMapperConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.mapper.ObjectMapperType;
import io.restassured.specification.RequestSpecification;

public final class RequestSpecFactory {

    private final EnvironmentConfig config;

    public RequestSpecFactory(EnvironmentConfig config) {
        this.config = config;
    }

    public RequestSpecification create() {
        return new RequestSpecBuilder()
                .setBaseUri(config.baseUrl())
                .setAccept(ContentType.JSON)
                .setConfig(
                        RestAssuredConfig.config()
                                .objectMapperConfig(
                                        ObjectMapperConfig.objectMapperConfig()
                                                .defaultObjectMapperType(
                                                        ObjectMapperType.JACKSON_2))
                                .httpClient(
                                        HttpClientConfig.httpClientConfig()
                                                .setParam(
                                                        "http.connection.timeout",
                                                        config.connectionTimeout())
                                                .setParam(
                                                        "http.socket.timeout",
                                                        config.readTimeout())))
                .addFilter(HttpReportingFilters.create())
                .build();
    }
}
