package com.qa.models.response;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceResponse(

        long id,

        @JsonProperty("contact_id")
        Long contactId,

        @JsonProperty("invoice_date")
        String invoiceDate,

        List<String> positions,

        BigDecimal total,

        String currency,

        String email

) {}
