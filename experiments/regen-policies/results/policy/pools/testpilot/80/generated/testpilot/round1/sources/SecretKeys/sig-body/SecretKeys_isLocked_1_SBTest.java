package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#isLocked()}.
 *
 * The method returns {@code true} when the thread‑local {@code LOCKED} flag is {@code null}
 * or {@code Boolean.TRUE}, and {@code false} when it is {@code Boolean.FALSE}.
 *
 * The test manipulates the private static {@code LOCKED} field via reflection so that
 * we can exercise all three branches in a single {@code @Test} method.
 */
public class SecretKeys_isLocked_1_SBTest {

    @Test
    public void testIsLocked() throws Exception {
        // Obtain the private static ThreadLocal<Boolean> LOCKED field
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);

        // 1️⃣  LOCKED == null  →  isLocked() should return true
        locked.remove(); // clears the ThreadLocal for the current thread (makes get() return null)
        assertTrue("isLocked() should be true when LOCKED is null", SecretKeys.isLocked());

        // 2️⃣  LOCKED == Boolean.FALSE  →  isLocked() should return false
        locked.set(Boolean.FALSE);
        assertFalse("isLocked() should be false when LOCKED is Boolean.FALSE", SecretKeys.isLocked());

        // 3️⃣  LOCKED == Boolean.TRUE  →  isLocked() should return true
        locked.set(Boolean.TRUE);
        assertTrue("isLocked() should be true when LOCKED is Boolean.TRUE", SecretKeys.isLocked());

        // Clean up – avoid side‑effects for other tests
        locked.remove();
    }
}
