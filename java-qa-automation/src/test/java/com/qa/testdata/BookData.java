package com.qa.testdata;

import com.qa.api.models.request.BookRequest;
import java.math.BigDecimal;
import java.util.UUID;

public final class BookData {

    private BookData() {}

    public static BookRequest valid() {
        return valid(new BigDecimal("35.50"));
    }

    public static BookRequest valid(BigDecimal price) {
        return new BookRequest("Book-" + UUID.randomUUID(), "Training Author", price);
    }
}
