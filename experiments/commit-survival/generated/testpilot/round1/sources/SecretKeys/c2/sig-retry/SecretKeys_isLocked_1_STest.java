package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link SecretKeys#isLocked()}.
 *
 * The test manipulates the internal lock flag of {@link SecretKeys}
 * via reflection so that both the unlocked and locked states can be verified
 * within a single test method. It does not rely on a concrete field name,
 * but instead discovers the first static {@code boolean} field in the class,
 * which corresponds to the lock flag in all current SmallRye Config versions.
 */
public class SecretKeys_isLocked_1_STest {

    @Test
    public void testIsLocked() throws Exception {
        // Find the static boolean field that represents the lock state.
        Field lockField = null;
        for (Field f : SecretKeys.class.getDeclaredFields()) {
            if (f.getType() == boolean.class && Modifier.isStatic(f.getModifiers())) {
                lockField = f;
                break;
            }
        }
        assertNotNull("Unable to locate the lock flag field in SecretKeys", lockField);
        lockField.setAccessible(true);

        // Ensure the initial state is unlocked.
        lockField.setBoolean(null, false);
        assertFalse("SecretKeys should be unlocked after setting flag to false",
                SecretKeys.isLocked());

        // Switch to the locked state and verify.
        lockField.setBoolean(null, true);
        assertTrue("SecretKeys should be locked after setting flag to true",
                SecretKeys.isLocked());

        // Clean‑up: reset to unlocked to avoid side‑effects for other tests.
        lockField.setBoolean(null, false);
    }
}
