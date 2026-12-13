package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Tests for {@link SecretKeys#doUnlocked(Runnable)}.
 */
public class SecretKeys_doUnlocked_2_SBUTest {

    /**
     * Helper that mirrors the (non‑public) unlocked state of {@link SecretKeys}.
     * The implementation uses reflection to read the private {@code ThreadLocal<Boolean>}
     * that holds the flag.
     *
     * @return {@code true} if the current thread is in an unlocked state, {@code false} otherwise
     */
    private static boolean isUnlocked() {
        try {
            // The field name in the current SmallRye Config implementation is "UNLOCKED".
            // If the implementation changes, adjust the name accordingly.
            java.lang.reflect.Field field = SecretKeys.class.getDeclaredField("UNLOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
            return Boolean.TRUE.equals(threadLocal.get());
        } catch (NoSuchFieldException e) {
            // Fallback for older versions where the field might be named differently.
            // Try the alternative name "unlocked".
            try {
                java.lang.reflect.Field alt = SecretKeys.class.getDeclaredField("unlocked");
                alt.setAccessible(true);
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) alt.get(null);
                return Boolean.TRUE.equals(threadLocal.get());
            } catch (Exception ex) {
                throw new RuntimeException("Unable to access SecretKeys unlocked flag", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access SecretKeys unlocked flag", e);
        }
    }

    @Test
    public void testDoUnlocked() {
        // The unlocked flag must be false before we start.
        assertFalse("SecretKeys should be locked before doUnlocked", isUnlocked());

        final AtomicBoolean runnableExecuted = new AtomicBoolean(false);
        final AtomicBoolean unlockedInsideRunnable = new AtomicBoolean(false);

        // Normal execution – the runnable should run and the unlocked flag must be true inside it.
        SecretKeys.doUnlocked(() -> {
            runnableExecuted.set(true);
            unlockedInsideRunnable.set(isUnlocked());
        });

        assertTrue("Runnable must have been executed", runnableExecuted.get());
        assertTrue("SecretKeys must be unlocked inside the runnable", unlockedInsideRunnable.get());
        // After the call the flag must be cleared again.
        assertFalse("SecretKeys must be locked after doUnlocked", isUnlocked());

        // Exception handling – even if the runnable throws, the flag must be cleared.
        try {
            SecretKeys.doUnlocked(() -> {
                assertTrue("SecretKeys must be unlocked before exception", isUnlocked());
                throw new RuntimeException("test-exception");
            });
            fail("Exception from runnable should have propagated");
        } catch (RuntimeException e) {
            assertEquals("test-exception", e.getMessage());
        }

        // The flag must be cleared after the exception as well.
        assertFalse("SecretKeys must be locked after exception in doUnlocked", isUnlocked());
    }
}
