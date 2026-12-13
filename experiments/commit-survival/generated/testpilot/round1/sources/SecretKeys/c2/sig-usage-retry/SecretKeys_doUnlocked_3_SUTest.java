package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    /**
     * Uses reflection to read the private {@code UNLOCKED} ThreadLocal flag inside {@link SecretKeys}.
     *
     * @return {@code true} if the current thread is marked as unlocked, {@code false} otherwise
     */
    private static boolean isUnlockedViaReflection() {
        try {
            // The field name in the current SmallRye Config implementation is "UNLOCKED".
            // If the implementation changes, this test will need to be updated accordingly.
            Field field = SecretKeys.class.getDeclaredField("UNLOCKED");
            field.setAccessible(true);
            Object tlObj = field.get(null);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) tlObj;
            return Boolean.TRUE.equals(tl.get());
        } catch (NoSuchFieldException e) {
            // If the field does not exist, the test cannot verify the lock state.
            // Fail fast with a clear message.
            throw new AssertionError("SecretKeys does not contain a field named UNLOCKED", e);
        } catch (Exception e) {
            throw new AssertionError("Unable to access SecretKeys.UNLOCKED via reflection", e);
        }
    }

    @Test
    public void testDoUnlocked() {
        // Pre‑condition: the unlocked flag must be false before the call
        assertFalse("SecretKeys should start locked", isUnlockedViaReflection());

        // Supplier that asserts the unlocked flag is true while being executed
        Supplier<String> supplier = () -> {
            assertTrue("SecretKeys must be unlocked inside the supplier", isUnlockedViaReflection());
            return "secretValue";
        };

        // Execute the method under test
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier's result is returned unchanged
        assertEquals("secretValue", result);

        // Post‑condition: the unlocked flag must be restored to false after execution
        assertFalse("SecretKeys must be locked again after doUnlocked", isUnlockedViaReflection());
    }
}
