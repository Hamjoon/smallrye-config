package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doLocked_4_STest {

    @Test
    public void testDoLocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doLocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that an exception thrown by the runnable propagates out of doLocked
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
