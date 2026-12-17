package com.training.api.invoices;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record Invoice(

        long id,

        @JsonProperty("contact_id")
        Long contactId,

        @JsonProperty("invoice_date")
        String invoiceDate,

        List<String> positions,

        BigDecimal total,

        String currency,

        String email

) {
    public Invoice {
        positions = List.copyOf(positions);
    }
}
