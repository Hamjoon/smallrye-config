package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SecretKeys_isLocked_1_SBTest {

    @Test
    public void testIsLocked() throws Exception {
        // Obtain the private static ThreadLocal<Boolean> LOCKED field via reflection
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);

        // Ensure a clean state before the first assertion
        lockThreadLocal.remove();

        // 1. When LOCKED.get() returns null, isLocked() should return true
        assertTrue("isLocked() should be true when LOCKED is null", SecretKeys.isLocked());

        // 2. When LOCKED is explicitly set to FALSE, isLocked() should return false
        lockThreadLocal.set(Boolean.FALSE);
        assertFalse("isLocked() should be false when LOCKED is FALSE", SecretKeys.isLocked());

        // 3. When LOCKED is explicitly set to TRUE, isLocked() should return true
        lockThreadLocal.set(Boolean.TRUE);
        assertTrue("isLocked() should be true when LOCKED is TRUE", SecretKeys.isLocked());

        // Clean up after test
        lockThreadLocal.remove();
    }
}
