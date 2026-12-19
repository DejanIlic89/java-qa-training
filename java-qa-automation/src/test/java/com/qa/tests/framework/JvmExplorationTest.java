package com.qa.tests.framework;

import org.junit.jupiter.api.Test;

class JvmExplorationTest {

    @Test
    void firstTest() {
        printExecutionContext();
    }

    @Test
    void secondTest() {
        printExecutionContext();
    }

    private void printExecutionContext() {

        System.out.println("Process ID: " + ProcessHandle.current().pid());

        System.out.println("Thread: " + Thread.currentThread().getName());

        System.out.println("Object identity: " + System.identityHashCode(this));

        System.out.println("--------------");
    }
}
