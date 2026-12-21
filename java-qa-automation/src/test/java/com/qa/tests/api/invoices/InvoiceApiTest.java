package com.qa.tests.api.invoices;

import static org.hamcrest.Matchers.anyOf;
import static org.hamcrest.Matchers.is;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.qa.api.models.response.InvoiceResponse;
import com.qa.core.cleanup.CleanupRegistry;
import com.qa.execution.jupiter.extensions.CleanupRegistryExtension;
import com.qa.execution.jupiter.extensions.FrameworkComponentsExtension;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.InvoiceData;
import java.math.BigDecimal;
import java.util.Map;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

@Tag("api")
@Tag("invoices")
@ExtendWith({FrameworkComponentsExtension.class, CleanupRegistryExtension.class})
public class InvoiceApiTest {

    private final FrameworkComponents app;

    public InvoiceApiTest(FrameworkComponents app) {
        this.app = app;
    }

    @Tag("smoke")
    @Test
    void shouldCreateRetrievePatchAndDeleteInvoice(CleanupRegistry cleanup) {
        var request = InvoiceData.withTotal(new BigDecimal("100.00"));

        InvoiceResponse created =
                app.invoices()
                        .create(request)
                        .then()
                        .statusCode(201)
                        .extract()
                        .as(InvoiceResponse.class);

        long invoiceId = created.id();

        cleanup.register(
                "Delete invoice " + invoiceId,
                () -> app.invoices().delete(invoiceId).then().statusCode(anyOf(is(204), is(404))));

        InvoiceResponse read =
                app.invoices()
                        .get(invoiceId)
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(InvoiceResponse.class);

        assertEquals(created.id(), read.id());
        assertEquals(request.contactId(), read.contactId());
        assertEquals(0, read.total().compareTo(request.total()));

        InvoiceResponse changed =
                app.invoices()
                        .patch(invoiceId, Map.of("total", new BigDecimal("120.00")))
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(InvoiceResponse.class);

        assertEquals("CHF", changed.currency());
        assertEquals(0, changed.total().compareTo(new BigDecimal("120.00")));

        InvoiceResponse currencyChanged =
                app.invoices()
                        .patch(invoiceId, Map.of("currency", "EUR"))
                        .then()
                        .statusCode(200)
                        .extract()
                        .as(InvoiceResponse.class);

        assertEquals("EUR", currencyChanged.currency());
        assertEquals(0, currencyChanged.total().compareTo(changed.total()));

        // Verify deletion as part of the test.
        app.invoices().delete(invoiceId).then().statusCode(204);

        app.invoices().get(invoiceId).then().statusCode(404);

        app.invoices().delete(invoiceId).then().statusCode(404);
    }

    @ParameterizedTest
    @ValueSource(strings = {"0", "-0.01"})
    void shouldRejectNonPositiveTotal(String total) {
        app.invoices().create(InvoiceData.withTotal(new BigDecimal(total))).then().statusCode(400);
    }
}
