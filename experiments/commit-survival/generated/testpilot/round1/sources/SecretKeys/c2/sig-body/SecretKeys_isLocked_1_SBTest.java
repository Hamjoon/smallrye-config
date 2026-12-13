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
        // Access the private static ThreadLocal<Boolean> LOCKED field via reflection
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);

        // Preserve the original value so we can restore it after the test
        Boolean original = locked.get();

        try {
            // 1. When LOCKED is null (i.e., removed), isLocked() should return true
            locked.remove();
            assertTrue("Expected true when LOCKED is null", SecretKeys.isLocked());

            // 2. When LOCKED is Boolean.TRUE, isLocked() should return true
            locked.set(Boolean.TRUE);
            assertTrue("Expected true when LOCKED is true", SecretKeys.isLocked());

            // 3. When LOCKED is Boolean.FALSE, isLocked() should return false
            locked.set(Boolean.FALSE);
            assertFalse("Expected false when LOCKED is false", SecretKeys.isLocked());
        } finally {
            // Restore the original state to avoid side‑effects for other tests
            if (original == null) {
                locked.remove();
            } else {
                locked.set(original);
            }
        }
    }
}
