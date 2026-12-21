package com.qa.bdd.hooks;

import com.qa.core.cleanup.CleanupRegistry;
import io.cucumber.java.After;

public class CleanupHooks {

    private final CleanupRegistry cleanup;

    public CleanupHooks(CleanupRegistry cleanup) {
        this.cleanup = cleanup;
    }

    @After(order = 0)
    public void cleanTestData() {
        cleanup.close();
    }
}
