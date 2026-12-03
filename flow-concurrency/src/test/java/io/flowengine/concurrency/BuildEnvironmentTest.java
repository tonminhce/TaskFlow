package io.flowengine.concurrency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class BuildEnvironmentTest {
    @Test
    void runsOnJava25() {
        assertEquals(25, Runtime.version().feature());
    }
}
