package com.qa.models.request;

import java.math.BigDecimal;

public record BookRequest(
        String title,
        String author,
        BigDecimal price
) {}
