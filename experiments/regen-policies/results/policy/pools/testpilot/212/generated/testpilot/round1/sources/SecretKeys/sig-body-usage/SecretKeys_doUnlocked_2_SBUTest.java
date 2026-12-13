package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SBUTest {

    @Test
    public void testDoUnlocked() {
        // ---- Normal execution: the runnable should be invoked exactly once ----
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // ---- Exception propagation: a runnable that throws should let the exception bubble up ----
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
