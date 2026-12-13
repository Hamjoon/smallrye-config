package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class SecretKeys_doUnlocked_2_SBTest {

    @Test
    public void testDoUnlocked() {
        // 1. Verify that the runnable is executed exactly once
        Runnable mockRunnable = Mockito.mock(Runnable.class);
        SecretKeys.doUnlocked(mockRunnable);
        Mockito.verify(mockRunnable, Mockito.times(1)).run();

        // 2. Verify that exceptions thrown by the runnable are propagated
        Runnable throwingRunnable = () -> {
            throw new IllegalStateException("test");
        };
        try {
            SecretKeys.doUnlocked(throwingRunnable);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("test", e.getMessage());
        }
    }
}
