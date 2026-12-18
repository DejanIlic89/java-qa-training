package com.qa.cleanup;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Objects;

public final class CleanupRegistry implements AutoCloseable {

    private final Deque<CleanupAction> actions = new ArrayDeque<>();

    private boolean closed;

    public void register(String description, Runnable action) {
        if (closed) {
            throw new IllegalStateException("Cleanup registry is already closed");
        }

        actions.push(new CleanupAction(description, Objects.requireNonNull(action)));
    }

    @Override
    public void close() {
        if (closed) {
            return;
        }

        closed = true;

        AssertionError failure = null;

        while (!actions.isEmpty()) {
            CleanupAction action = actions.pop();

            try {
                action.operation().run();
            } catch (RuntimeException | AssertionError exception) {
                if (failure == null) {
                    failure = new AssertionError("Test data cleanup failed");
                }

                failure.addSuppressed(new AssertionError(action.description(), exception));
            }
        }

        if (failure != null) {
            throw failure;
        }
    }

    private record CleanupAction(String description, Runnable operation) {}
}
