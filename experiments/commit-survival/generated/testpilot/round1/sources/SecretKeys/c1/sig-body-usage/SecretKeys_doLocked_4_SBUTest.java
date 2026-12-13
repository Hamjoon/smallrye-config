package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SBUTest {

    @Test
    public void testDoLocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that a RuntimeException thrown by the runnable propagates out of doLocked
        Runnable throwingRunnable = new Runnable() {
            @Override
            public void run() {
                throw new IllegalStateException("boom");
            }
        };
        try {
            SecretKeys.doLocked(throwingRunnable);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
    }
}
