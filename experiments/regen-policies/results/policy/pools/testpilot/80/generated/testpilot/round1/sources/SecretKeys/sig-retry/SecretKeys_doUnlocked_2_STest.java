package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_2_STest {

    /**
     * Helper that uses reflection to read the internal unlocked flag of {@link SecretKeys}.
     * The actual implementation of {@code SecretKeys} does not expose a public {@code isUnlocked()}
     * method, so we need to access the private static field directly.
     */
    private static boolean isUnlocked() {
        try {
            Field unlockedField = SecretKeys.class.getDeclaredField("unlocked");
            unlockedField.setAccessible(true);
            return (boolean) unlockedField.get(null);
        } catch (NoSuchFieldException e) {
            // Some versions of SecretKeys use a ThreadLocal<Boolean> named "unlocked"
            try {
                Field threadLocalField = SecretKeys.class.getDeclaredField("unlocked");
                threadLocalField.setAccessible(true);
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) threadLocalField.get(null);
                Boolean value = tl.get();
                return value != null && value;
            } catch (Exception ex) {
                throw new RuntimeException("Unable to determine unlocked state", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to determine unlocked state", e);
        }
    }

    @Test
    public void testDoUnlocked() {
        // Initially the unlocked flag must be false
        assertFalse("SecretKeys should be locked before doUnlocked", isUnlocked());

        // Capture the state inside the unlocked block
        final boolean[] insideUnlocked = new boolean[1];
        SecretKeys.doUnlocked(() -> insideUnlocked[0] = isUnlocked());

        // Inside the runnable the flag must be true
        assertTrue("SecretKeys should be unlocked inside doUnlocked", insideUnlocked[0]);

        // After the runnable finishes the flag must be restored to false
        assertFalse("SecretKeys should be locked again after doUnlocked", isUnlocked());

        // Verify that an exception thrown from the runnable does not leave the flag in the unlocked state
        try {
            SecretKeys.doUnlocked(() -> {
                assertTrue("SecretKeys must be unlocked while runnable runs", isUnlocked());
                throw new RuntimeException("expected");
            });
            fail("RuntimeException expected from runnable");
        } catch (RuntimeException e) {
            assertEquals("expected", e.getMessage());
        }

        // The flag must be reset even after an exception
        assertFalse("SecretKeys must be locked after exception in doUnlocked", isUnlocked());
    }
}
