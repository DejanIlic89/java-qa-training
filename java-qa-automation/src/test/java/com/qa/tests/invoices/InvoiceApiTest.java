package com.qa.tests.invoices;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qa.extensions.FrameworkComponentsExtension;
import com.qa.models.response.InvoiceResponse;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.InvoiceData;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@ExtendWith(FrameworkComponentsExtension.class)
class InvoiceApiTest {

    private final FrameworkComponents app;

    InvoiceApiTest(FrameworkComponents app) {
        this.app = app;
    }

    @Test
    void shouldCreateRetrievePatchAndDeleteInvoice() {
        var request = InvoiceData.withTotal(new BigDecimal("100.00"));

        InvoiceResponse created =
                app.invoices().create(request).then().statusCode(201).extract().as(InvoiceResponse.class);

        try {
            InvoiceResponse read = app.invoices()
                    .get(created.id())
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(InvoiceResponse.class);

            assertEquals(created.id(), read.id());
            assertEquals(request.contactId(), read.contactId());
            assertEquals(0, read.total().compareTo(request.total()));

            InvoiceResponse changed = app.invoices()
                    .patch(created.id(), Map.of("total", new BigDecimal("120.00")))
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(InvoiceResponse.class);

            assertEquals("CHF", changed.currency());
            assertEquals(0, changed.total().compareTo(new BigDecimal("120.00")));

            InvoiceResponse currencyChanged = app.invoices()
                    .patch(created.id(), Map.of("currency", "EUR"))
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(InvoiceResponse.class);

            assertEquals("EUR", currencyChanged.currency());
            assertEquals(0, currencyChanged.total().compareTo(changed.total()));

            // Currency-only patch behavior is an explicit training
            // assumption, not confirmed bexio behavior.

        } finally {
            app.invoices().delete(created.id()).then().statusCode(204);
        }

        app.invoices().get(created.id()).then().statusCode(404);

        app.invoices().delete(created.id()).then().statusCode(404);
    }

    @ParameterizedTest(name = "[{index}] Reject invoice total: {0}")
    @ValueSource(strings = {"0", "-0.01"})
    void shouldRejectNonPositiveTotal(String total) {
        app.invoices()
                .create(InvoiceData.withTotal(new BigDecimal(total)))
                .then()
                .statusCode(400);
    }
}
