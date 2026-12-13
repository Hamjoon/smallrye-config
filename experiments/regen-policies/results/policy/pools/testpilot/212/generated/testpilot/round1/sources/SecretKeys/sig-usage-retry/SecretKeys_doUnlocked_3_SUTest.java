package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    /**
     * Retrieves the {@code ThreadLocal<Boolean>} that holds the unlocked flag inside {@link SecretKeys}.
     *
     * @return the thread‑local flag
     * @throws Exception if the field cannot be accessed
     */
    private static ThreadLocal<Boolean> getUnlockedFlag() throws Exception {
        // The current SmallRye Config implementation stores the flag in a private static field
        // called "unlocked".  We access it via reflection because the public API no longer
        // exposes an {@code isUnlocked()} method.
        Field field = SecretKeys.class.getDeclaredField("unlocked");
        field.setAccessible(true);
        Object value = field.get(null);
        assertTrue("SecretKeys.unlocked field should be a ThreadLocal", value instanceof ThreadLocal);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) value;
        return tl;
    }

    @Test
    public void testDoUnlocked() throws Exception {
        ThreadLocal<Boolean> unlocked = getUnlockedFlag();

        // Before calling doUnlocked the secret‑key handling must be locked
        assertFalse("SecretKeys should be locked before the call", unlocked.get());

        // Supplier that checks the unlocked flag while being executed
        Supplier<String> supplier = () -> {
            assertTrue("SecretKeys must be unlocked inside the supplier", unlocked.get());
            return "the-secret-value";
        };

        // Execute the supplier via doUnlocked
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier's result is returned unchanged
        assertEquals("the-secret-value", result);

        // After the call the unlocked flag must be restored to its original (locked) state
        assertFalse("SecretKeys must be locked again after doUnlocked returns", unlocked.get());
    }
}
