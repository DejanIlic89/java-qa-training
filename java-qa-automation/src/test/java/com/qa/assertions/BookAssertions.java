package com.qa.assertions;

import com.qa.models.request.BookRequest;
import com.qa.models.response.BookResponse;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

public final class BookAssertions {
    private BookAssertions() {
    }

    public static void matches(BookResponse actual, BookRequest expected) {
        assertTrue(actual.id() > 0, "Generated ID");
        assertEquals(actual.title(), expected.title());
        assertEquals(actual.author(), expected.author());
        assertEquals(actual.price().compareTo(expected.price()), 0, "Numeric price");
    }
}
