package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBTest {

    @Test
    public void testDoLocked() {
        // ----- normal execution: the runnable must be invoked exactly once -----
        Runnable normalRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(normalRunnable);
        Mockito.verify(normalRunnable, Mockito.times(1)).run();

        // ----- exception propagation: a RuntimeException thrown by the runnable
        // must be re‑thrown by doLocked -----
        Runnable throwingRunnable = () -> {
            throw new IllegalStateException("boom");
        };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected IllegalStateException to be propagated");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
