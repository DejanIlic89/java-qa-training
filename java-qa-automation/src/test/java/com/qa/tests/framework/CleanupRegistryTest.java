package com.qa.tests.framework;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.qa.core.cleanup.CleanupRegistry;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

@Tag("framework")
class CleanupRegistryTest {

    @Test
    void shouldExecuteCleanupInReverseOrder() {
        CleanupRegistry registry = new CleanupRegistry();
        List<String> executionOrder = new ArrayList<>();

        registry.register("Delete book", () -> executionOrder.add("book"));

        registry.register("Delete invoice", () -> executionOrder.add("invoice"));

        registry.close();

        assertEquals(List.of("invoice", "book"), executionOrder);
    }

    @Test
    void shouldContinueCleanupWhenAnActionFails() {
        CleanupRegistry registry = new CleanupRegistry();
        List<String> executionOrder = new ArrayList<>();

        registry.register("Delete book", () -> executionOrder.add("book"));

        registry.register(
                "Delete invoice",
                () -> {
                    throw new IllegalStateException("API unavailable");
                });

        AssertionError error = assertThrows(AssertionError.class, registry::close);

        assertEquals(List.of("book"), executionOrder);
        assertEquals(1, error.getSuppressed().length);
    }

    @Test
    void shouldNotExecuteCleanupTwice() {
        CleanupRegistry registry = new CleanupRegistry();
        List<String> executionOrder = new ArrayList<>();

        registry.register("Delete book", () -> executionOrder.add("book"));

        registry.close();
        registry.close();

        assertEquals(List.of("book"), executionOrder);
    }
}
