package com.qa.tests.framework;

import static org.junit.jupiter.api.Assertions.assertSame;

import com.qa.cleanup.CleanupRegistry;
import com.qa.extensions.CleanupRegistryExtension;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(CleanupRegistryExtension.class)
class LifecycleProbeTest {

    private CleanupRegistry registry;

    @BeforeAll
    static void beforeAll() {
        System.out.println("BEFORE ALL");
    }

    LifecycleProbeTest() {
        System.out.println("CONSTRUCTOR: " + System.identityHashCode(this));
    }

    @BeforeEach
    void beforeEach(CleanupRegistry cleanup) {
        registry = cleanup;

        System.out.println("BEFORE EACH - Registry: " + System.identityHashCode(cleanup));

        cleanup.register("Demo cleanup", () -> System.out.println("CLEANUP EXECUTED"));
    }

    @Test
    void firstTest(CleanupRegistry cleanup, TestInfo testInfo) {
        assertSame(registry, cleanup);
        System.out.println(testInfo.getDisplayName());
    }

    @Test
    void secondTest(CleanupRegistry cleanup, TestInfo testInfo) {
        assertSame(registry, cleanup);
        System.out.println(testInfo.getDisplayName());
    }

    @AfterEach
    void afterEach() {
        System.out.println("AFTER EACH");
    }

    @AfterAll
    static void afterAll() {
        System.out.println("AFTER ALL");
    }
}
