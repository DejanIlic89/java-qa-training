package com.qa.tests.invoices;

import static org.testng.Assert.assertEquals;

import com.qa.models.response.InvoiceResponse;
import com.qa.support.FrameworkComponents;
import com.qa.testdata.InvoiceData;
import java.math.BigDecimal;
import java.util.Map;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

public class InvoiceApiTest {
    private final FrameworkComponents app = new FrameworkComponents();

    @Test
    public void shouldCreateRetrievePatchAndDeleteInvoice() {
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
            assertEquals(read.id(), created.id());
            assertEquals(read.contactId(), request.contactId());
            assertEquals(read.total().compareTo(request.total()), 0);
            InvoiceResponse changed = app.invoices()
                    .patch(created.id(), Map.of("total", new BigDecimal("120.00")))
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(InvoiceResponse.class);
            assertEquals(changed.currency(), "CHF");
            assertEquals(changed.total().compareTo(new BigDecimal("120.00")), 0);
            InvoiceResponse currencyChanged = app.invoices()
                    .patch(created.id(), Map.of("currency", "EUR"))
                    .then()
                    .statusCode(200)
                    .extract()
                    .as(InvoiceResponse.class);
            assertEquals(currencyChanged.currency(), "EUR");
            assertEquals(currencyChanged.total().compareTo(changed.total()), 0);
            // Currency-only patch behavior is an explicit training assumption, not confirmed bexio behavior.
        } finally {
            app.invoices().delete(created.id()).then().statusCode(204);
        }
        app.invoices().get(created.id()).then().statusCode(404);
        app.invoices().delete(created.id()).then().statusCode(404);
    }

    @DataProvider(name = "invalidTotals", parallel = true)
    public Object[][] invalidTotals() {
        return new Object[][] {{"0"}, {"-0.01"}};
    }

    @Test(dataProvider = "invalidTotals")
    public void shouldRejectNonPositiveTotal(String total) {
        app.invoices()
                .create(InvoiceData.withTotal(new BigDecimal(total)))
                .then()
                .statusCode(400);
    }
}
