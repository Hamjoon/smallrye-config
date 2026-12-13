package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBUTest {

    @Test
    public void testDoLocked() {
        // ---- normal execution: the runnable should be invoked exactly once ----
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // ---- exception propagation: a runnable that throws should let the exception bubble up ----
        Runnable throwingRunnable = () -> {
            throw new IllegalStateException("boom");
        };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
