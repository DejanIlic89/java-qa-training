package com.qa.api.assertions;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.qa.api.models.request.BookRequest;
import com.qa.api.models.response.BookResponse;

public final class BookAssertions {

    private BookAssertions() {}

    public static void matches(BookResponse actual, BookRequest expected) {
        assertEquals(expected.title(), actual.title(), "Book title mismatch");
        assertEquals(expected.author(), actual.author(), "Book author mismatch");
        assertEquals(0, expected.price().compareTo(actual.price()), "Book price mismatch");
        assertTrue(actual.id() > 0, "Book ID should be positive");
    }
}
