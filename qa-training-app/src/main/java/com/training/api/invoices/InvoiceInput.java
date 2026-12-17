package com.training.api.invoices;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

public record InvoiceInput(

        @JsonProperty("contact_id")
        @Positive
        Long contactId,

        @JsonProperty("invoice_date")
        @NotBlank
        String invoiceDate,

        @NotEmpty
        List<@NotBlank String> positions,

        @NotNull
        @DecimalMin("0.01")
        BigDecimal total,

        @NotBlank
        @Pattern(regexp = "[A-Z]{3}")
        String currency,

        @Email
        String email

) {}
