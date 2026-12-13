package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SBTest {

    /**
     * Sets the thread‑local {@code LOCKED} flag inside {@link SecretKeys}
     * using reflection. The field is private, so we have to make it
     * accessible.
     */
    private static void setLockedFlag(Boolean value) {
        try {
            Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
            lockedField.setAccessible(true);
            // The field is a ThreadLocal<Boolean>
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) lockedField.get(null);
            if (value == null) {
                tl.remove();
            } else {
                tl.set(value);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /**
     * Retrieves the current value of the private {@code LOCKED} thread‑local
     * flag inside {@link SecretKeys}. Returns {@code null} if the flag is
     * not set for the current thread.
     */
    private static Boolean getLockedFlag() {
        try {
            Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
            lockedField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) lockedField.get(null);
            return tl.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testDoUnlocked() {
        // ----- Scenario 1: SecretKeys is locked -----
        // Simulate a locked state by setting the thread‑local flag via reflection.
        setLockedFlag(Boolean.TRUE);

        final boolean[] calledLocked = {false};
        String resultLocked = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                calledLocked[0] = true;
                return "lockedValue";
            }
        });

        // Verify the supplier was invoked and the correct value is returned.
        assertTrue("Supplier should have been called when locked", calledLocked[0]);
        assertEquals("lockedValue", resultLocked);

        // After the call the thread‑local flag must be cleared (removed).
        assertNull("LOCKED should be cleared after unlocked execution", getLockedFlag());

        // ----- Scenario 2: SecretKeys is not locked -----
        // Ensure the lock flag is absent.
        assertNull("LOCKED should be null before the unlocked scenario", getLockedFlag());

        final boolean[] calledUnlocked = {false};
        String resultUnlocked = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                calledUnlocked[0] = true;
                return "unlockedValue";
            }
        });

        // Verify the supplier was invoked and the correct value is returned.
        assertTrue("Supplier should have been called when not locked", calledUnlocked[0]);
        assertEquals("unlockedValue", resultUnlocked);

        // The LOCKED flag must remain untouched (still null) after the call.
        assertNull("LOCKED should remain null after normal execution", getLockedFlag());
    }
}
