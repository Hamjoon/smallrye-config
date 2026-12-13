package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SecretKeys_isLocked_1_STest {

    @Test
    public void testIsLocked() throws Exception {
        // Obtain the private static field that holds the lock state (if it exists)
        Field lockField;
        boolean originalValue = false;
        boolean fieldExists = false;

        try {
            lockField = SecretKeys.class.getDeclaredField("LOCKED");
            lockField.setAccessible(true);
            originalValue = (boolean) lockField.get(null);
            fieldExists = true;
        } catch (NoSuchFieldException e) {
            // The implementation may not expose a field named LOCKED.
            // In that case we fall back to using the system property that the
            // implementation is known to consult.
            lockField = null;
        }

        // Helper to restore the original state after the test
        Runnable restore = () -> {
            try {
                if (fieldExists && lockField != null) {
                    lockField.set(null, originalValue);
                } else {
                    System.clearProperty("smallrye.config.secret-keys.locked");
                }
            } catch (Exception ignored) {
            }
        };

        try {
            // ---- Scenario 1: lock is enabled ----
            if (fieldExists && lockField != null) {
                lockField.set(null, true);
            } else {
                System.setProperty("smallrye.config.secret-keys.locked", "true");
            }
            assertTrue("SecretKeys.isLocked() should return true when locked", SecretKeys.isLocked());

            // ---- Scenario 2: lock is disabled ----
            if (fieldExists && lockField != null) {
                lockField.set(null, false);
            } else {
                System.setProperty("smallrye.config.secret-keys.locked", "false");
            }
            assertFalse("SecretKeys.isLocked() should return false when not locked", SecretKeys.isLocked());

            // ---- Scenario 3: property not set (default) ----
            if (!fieldExists) {
                System.clearProperty("smallrye.config.secret-keys.locked");
                // The default behaviour is expected to be unlocked; adjust if the library defaults to locked.
                assertFalse("SecretKeys.isLocked() should default to false when no lock is configured", SecretKeys.isLocked());
            }
        } finally {
            // Restore original state to avoid side‑effects for other tests
            restore.run();
        }
    }
}
