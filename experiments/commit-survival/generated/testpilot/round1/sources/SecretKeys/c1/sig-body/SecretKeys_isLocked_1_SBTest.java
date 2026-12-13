package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#isLocked()}.
 */
public class SecretKeys_isLocked_1_SBTest {

    @Test
    public void testIsLocked() throws Exception {
        // Obtain the private static ThreadLocal<Boolean> LOCKED field via reflection
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);

        // 1. When the ThreadLocal contains null, isLocked() should return true
        locked.remove(); // ensure no value (null)
        assertTrue("isLocked() should return true when LOCKED is null", SecretKeys.isLocked());

        // 2. When the ThreadLocal contains Boolean.TRUE, isLocked() should return true
        locked.set(Boolean.TRUE);
        assertTrue("isLocked() should return true when LOCKED is true", SecretKeys.isLocked());

        // 3. When the ThreadLocal contains Boolean.FALSE, isLocked() should return false
        locked.set(Boolean.FALSE);
        assertFalse("isLocked() should return false when LOCKED is false", SecretKeys.isLocked());

        // Clean up for other tests
        locked.remove();
    }
}
