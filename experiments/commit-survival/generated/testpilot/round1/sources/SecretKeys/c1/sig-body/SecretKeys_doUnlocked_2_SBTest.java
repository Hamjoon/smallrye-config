package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SBTest {

    @Test
    public void testDoUnlocked() {
        // 1. Normal execution – the runnable must be invoked exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2. Exception propagation – a RuntimeException thrown by the runnable
        //    must be re‑thrown by doUnlocked without being swallowed.
        Runnable throwingRunnable = new Runnable() {
            @Override
            public void run() {
                throw new IllegalStateException("boom");
            }
        };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
