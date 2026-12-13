package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 */
public class SecretKeys_doUnlocked_3_SBTest {

    @Test
    public void testDoUnlocked() {
        // -------------------------------------------------
        // 1. Unlocked path – the thread‑local lock is not set
        // -------------------------------------------------
        // make sure the lock is cleared
        SecretKeys.LOCKED.remove();

        final int[] unlockedCalls = {0};
        Supplier<String> unlockedSupplier = () -> {
            unlockedCalls[0]++;
            return "unlocked";
        };

        String unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);
        assertEquals("unlocked", unlockedResult);
        assertEquals("supplier must be invoked exactly once", 1, unlockedCalls[0]);
        // after execution the lock must still be absent
        assertNull("LOCKED should be null after unlocked execution", SecretKeys.LOCKED.get());

        // -------------------------------------------------
        // 2. Locked path – the thread‑local lock is set
        // -------------------------------------------------
        // simulate a locked state
        SecretKeys.LOCKED.set(true);

        final int[] lockedCalls = {0};
        Supplier<String> lockedSupplier = () -> {
            lockedCalls[0]++;
            return "locked";
        };

        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);
        assertEquals("locked", lockedResult);
        assertEquals("supplier must be invoked exactly once even when locked", 1, lockedCalls[0]);
        // the method must clean up the lock (remove the ThreadLocal entry)
        assertNull("LOCKED should be removed after locked execution", SecretKeys.LOCKED.get());
    }
}
