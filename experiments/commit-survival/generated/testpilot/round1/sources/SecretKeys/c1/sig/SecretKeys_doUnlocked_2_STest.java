package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SecretKeys#doUnlocked(Runnable)}.
 */
public class SecretKeys_doUnlocked_2_STest {

    @Test
    public void testDoUnlocked() {
        // Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // Verify that an exception thrown by the runnable propagates unchanged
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
