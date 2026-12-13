package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#isLocked()}.
 *
 * The test manipulates the internal {@code locked} flag of {@link SecretKeys}
 * via reflection so that both the unlocked and locked states can be verified
 * within a single test method.
 */
public class SecretKeys_isLocked_1_STest {

    @Test
    public void testIsLocked() throws Exception {
        // Obtain the private static field that holds the lock state.
        // The field name is "locked" in the current SmallRye Config implementation.
        Field lockedField = SecretKeys.class.getDeclaredField("locked");
        lockedField.setAccessible(true);

        // Ensure the initial state is unlocked.
        lockedField.setBoolean(null, false);
        assertFalse("SecretKeys should be unlocked after setting flag to false", SecretKeys.isLocked());

        // Switch to the locked state and verify.
        lockedField.setBoolean(null, true);
        assertTrue("SecretKeys should be locked after setting flag to true", SecretKeys.isLocked());

        // Clean‑up: reset to unlocked to avoid side‑effects for other tests.
        lockedField.setBoolean(null, false);
    }
}
