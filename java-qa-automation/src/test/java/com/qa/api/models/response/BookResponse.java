package com.qa.api.models.response;

import java.math.BigDecimal;

public record BookResponse(long id, String title, String author, BigDecimal price) {}
