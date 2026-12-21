package com.qa.tests.framework;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static com.github.tomakehurst.wiremock.stubbing.Scenario.STARTED;
import static io.restassured.RestAssured.given;
import static org.awaitility.Awaitility.await;
import static org.hamcrest.Matchers.equalTo;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.qa.api.specifications.RequestSpecFactory;
import com.qa.core.config.EnvironmentConfig;
import java.time.Duration;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("framework")
class PollingTest {

    @Test
    void shouldPollUntilCompleted() {
        WireMockServer server = new WireMockServer(options().dynamicPort());

        server.start();

        try {
            server.stubFor(
                    get(urlEqualTo("/jobs/42"))
                            .inScenario("job")
                            .whenScenarioStateIs(STARTED)
                            .willSetStateTo("done")
                            .willReturn(okJson("{\"status\":\"PROCESSING\"}")));

            server.stubFor(
                    get(urlEqualTo("/jobs/42"))
                            .inScenario("job")
                            .whenScenarioStateIs("done")
                            .willReturn(okJson("{\"status\":\"COMPLETED\"}")));

            var factory =
                    new RequestSpecFactory(
                            new EnvironmentConfig("mock", server.baseUrl(), 2000, 2000));

            await().atMost(Duration.ofSeconds(8))
                    .pollInterval(Duration.ofMillis(300))
                    .untilAsserted(
                            () ->
                                    given().spec(factory.create())
                                            .get("/jobs/42")
                                            .then()
                                            .statusCode(200)
                                            .body("status", equalTo("COMPLETED")));

            server.verify(2, getRequestedFor(urlEqualTo("/jobs/42")));

        } finally {
            server.stop();
        }
    }
}
