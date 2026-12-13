package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link SecretKeys#doUnlocked(Runnable)}.
 */
public class SecretKeys_doUnlocked_2_SBUTest {

    @Test
    public void testDoUnlocked() {
        // The unlocked flag must be false before we start.
        assertFalse("SecretKeys should be locked before doUnlocked", SecretKeys.isUnlocked());

        final AtomicBoolean runnableExecuted = new AtomicBoolean(false);
        final AtomicBoolean unlockedInsideRunnable = new AtomicBoolean(false);

        // Normal execution – the runnable should run and the unlocked flag must be true inside it.
        SecretKeys.doUnlocked(() -> {
            runnableExecuted.set(true);
            unlockedInsideRunnable.set(SecretKeys.isUnlocked());
        });

        assertTrue("Runnable must have been executed", runnableExecuted.get());
        assertTrue("SecretKeys must be unlocked inside the runnable", unlockedInsideRunnable.get());
        // After the call the flag must be cleared again.
        assertFalse("SecretKeys must be locked after doUnlocked", SecretKeys.isUnlocked());

        // Exception handling – even if the runnable throws, the flag must be cleared.
        try {
            SecretKeys.doUnlocked(() -> {
                assertTrue("SecretKeys must be unlocked before exception", SecretKeys.isUnlocked());
                throw new RuntimeException("test-exception");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            assertEquals("test-exception", e.getMessage());
        }

        // The flag must be cleared after the exception as well.
        assertFalse("SecretKeys must be locked after exception in doUnlocked", SecretKeys.isUnlocked());
    }
}
