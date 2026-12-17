package com.qa.models.request;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceRequest(

        @JsonProperty("contact_id")
        Long contactId,

        @JsonProperty("invoice_date")
        String invoiceDate,

        List<String> positions,

        BigDecimal total,

        String currency,
        String email

) {}
