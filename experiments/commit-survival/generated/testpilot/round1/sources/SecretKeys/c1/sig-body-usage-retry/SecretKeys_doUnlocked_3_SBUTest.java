package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SBUTest {

    @Test
    public void testDoUnlocked() throws Exception {
        // Access the private static ThreadLocal<Boolean> LOCKED field via reflection
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: SecretKeys is in a locked state
        // -----------------------------------------------------------------
        // Ensure a clean start
        lockThreadLocal.remove();
        // Simulate a locked state
        lockThreadLocal.set(Boolean.TRUE);

        final boolean[] lockSeenInside = new boolean[1];
        Supplier<String> lockedSupplier = () -> {
            // Inside the supplier the LOCKED thread‑local should have been set to false
            Boolean current = lockThreadLocal.get();
            lockSeenInside[0] = (current != null && !current);
            return "secret-value";
        };

        String lockedResult = SecretKeys.doUnlocked(lockedSupplier);
        assertEquals("secret-value", lockedResult);
        // Verify that the supplier observed the lock cleared (false)
        assertTrue("LOCKED should be false inside supplier when originally locked", lockSeenInside[0]);
        // After the call the thread‑local must be removed (null)
        assertNull("LOCKED must be cleared after doUnlocked", lockThreadLocal.get());

        // -----------------------------------------------------------------
        // Scenario 2: SecretKeys is not locked
        // -----------------------------------------------------------------
        // Ensure the thread‑local is not set
        lockThreadLocal.remove();

        final Boolean[] lockSeenInsideUnlocked = new Boolean[1];
        Supplier<String> unlockedSupplier = () -> {
            // Inside the supplier the LOCKED thread‑local is set to false by doUnlocked
            lockSeenInsideUnlocked[0] = lockThreadLocal.get();
            return "plain-value";
        };

        String unlockedResult = SecretKeys.doUnlocked(unlockedSupplier);
        assertEquals("plain-value", unlockedResult);
        // Verify that the supplier saw the lock set to false (not null)
        assertEquals("LOCKED should be false inside supplier when not locked", Boolean.FALSE, lockSeenInsideUnlocked[0]);
        // The thread‑local must still be null after the call
        assertNull("LOCKED must remain null after doUnlocked when not locked", lockThreadLocal.get());
    }
}
