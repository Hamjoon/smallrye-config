package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 *
 * The original test accessed the private {@code LOCKED} field directly, which is not allowed.
 * This version uses reflection to manipulate the {@code ThreadLocal<Boolean>} that backs the lock,
 * keeping the test behaviour unchanged while compiling against the public API.
 */
public class SecretKeys_doUnlocked_3_SBTest {

    /**
     * Retrieves the {@code ThreadLocal<Boolean>} instance that backs {@code SecretKeys.LOCKED}
     * via reflection.
     *
     * @return the thread‑local lock used by {@link SecretKeys}
     */
    @SuppressWarnings("unchecked")
    private static ThreadLocal<Boolean> lockThreadLocal() {
        try {
            Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
            lockField.setAccessible(true);
            return (ThreadLocal<Boolean>) lockField.get(null);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException("Unable to access SecretKeys.LOCKED via reflection", e);
        }
    }

    @Test
    public void testDoUnlocked() {
        // -------------------------------------------------
        // 1. Unlocked path – the thread‑local lock is not set
        // -------------------------------------------------
        // make sure the lock is cleared
        lockThreadLocal().remove();

        final int[] unlockedCalls = {0};
        Supplier<String> unlockedSupplier = () -> {
            unlockedCalls[0]++;
            return "unlocked";
        };

        String unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);
        assertEquals("unlocked", unlockedResult);
        assertEquals("supplier must be invoked exactly once", 1, unlockedCalls[0]);
        // after execution the lock must still be absent
        assertNull("LOCKED should be null after unlocked execution", lockThreadLocal().get());

        // -------------------------------------------------
        // 2. Locked path – the thread‑local lock is set
        // -------------------------------------------------
        // simulate a locked state
        lockThreadLocal().set(true);

        final int[] lockedCalls = {0};
        Supplier<String> lockedSupplier = () -> {
            lockedCalls[0]++;
            return "locked";
        };

        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);
        assertEquals("locked", lockedResult);
        assertEquals("supplier must be invoked exactly once even when locked", 1, lockedCalls[0]);
        // the method must clean up the lock (remove the ThreadLocal entry)
        assertNull("LOCKED should be removed after locked execution", lockThreadLocal().get());
    }
}
