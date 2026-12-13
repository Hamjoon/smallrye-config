package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_SUTest {

    @Test
    public void testDoLocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that a RuntimeException thrown by the runnable propagates out of doLocked
        boolean exceptionThrown = false;
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalStateException("boom");
            });
        } catch (IllegalStateException e) {
            exceptionThrown = true;
            assertEquals("boom", e.getMessage());
        }
        assertTrue("Expected IllegalStateException to be propagated", exceptionThrown);
    }
}
