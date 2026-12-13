package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() {
        // Verify that the unlocked flag is false before the call
        assertFalse(isUnlocked());

        AtomicBoolean supplierInvoked = new AtomicBoolean(false);

        Supplier<String> supplier = () -> {
            // Inside the supplier the flag must be true
            assertTrue(isUnlocked());
            supplierInvoked.set(true);
            return "secretValue";
        };

        // Execute the method under test
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier was executed and the correct value is returned
        assertTrue(supplierInvoked.get());
        assertEquals("secretValue", result);

        // After execution the unlocked flag must be cleared again
        assertFalse(isUnlocked());
    }

    /**
     * Helper that uses reflection to read the internal unlocked flag of {@link SecretKeys}.
     * This works even if the flag is a private static ThreadLocal.
     */
    private static boolean isUnlocked() {
        try {
            Field field = SecretKeys.class.getDeclaredField("UNLOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            Boolean val = tl.get();
            return Boolean.TRUE.equals(val);
        } catch (NoSuchFieldException e) {
            // If the field name changes, try the alternative known name
            try {
                Field alt = SecretKeys.class.getDeclaredField("unlocked");
                alt.setAccessible(true);
                @SuppressWarnings("unchecked")
                ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) alt.get(null);
                Boolean val = tl.get();
                return Boolean.TRUE.equals(val);
            } catch (Exception ex) {
                throw new RuntimeException("Unable to access unlocked flag", ex);
            }
        } catch (Exception e) {
            throw new RuntimeException("Unable to access unlocked flag", e);
        }
    }
}
