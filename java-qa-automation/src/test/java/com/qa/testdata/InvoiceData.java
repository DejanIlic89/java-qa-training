package com.qa.testdata;

import com.qa.models.request.InvoiceRequest;

import java.math.BigDecimal;
import java.util.List;

public final class InvoiceData {
    private InvoiceData() {
    }

    public static InvoiceRequest withTotal(BigDecimal total) {
        return new InvoiceRequest(123L, "2026-12-16", List.of("Consulting"), total, "CHF", null);
    }
}
