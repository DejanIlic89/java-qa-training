package com.qa.hooks;

import com.qa.cleanup.CleanupRegistry;
import io.cucumber.java.After;

public class CleanupHooks {

    private final CleanupRegistry cleanup;

    public CleanupHooks(CleanupRegistry cleanup) {
        this.cleanup = cleanup;
    }

    @After
    public void cleanTestData() {
        cleanup.close();
    }
}
