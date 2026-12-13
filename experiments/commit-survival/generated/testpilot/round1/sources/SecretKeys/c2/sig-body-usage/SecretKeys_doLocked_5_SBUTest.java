package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;

public class SecretKeys_doLocked_5_SBUTest {

    @Test
    public void testDoLocked() throws Exception {
        // -------------------------------------------------
        // Scenario 1: LOCKED is false before the call
        // -------------------------------------------------
        assertFalse("Lock should be initially false", SecretKeys.isLocked());

        final boolean[] supplierCalled = {false};
        Supplier<String> supplier = () -> {
            supplierCalled[0] = true;
            // Inside the supplier the lock must be true
            assertTrue("Lock must be true while supplier runs", SecretKeys.isLocked());
            return "firstResult";
        };

        String result = SecretKeys.doLocked(supplier);
        assertTrue("Supplier must have been called", supplierCalled[0]);
        assertEquals("firstResult", result);
        // After the call the lock must be cleared again
        assertFalse("Lock must be cleared after doLocked returns", SecretKeys.isLocked());

        // -------------------------------------------------
        // Scenario 2: LOCKED is already true before the call
        // -------------------------------------------------
        // Access the private ThreadLocal<Boolean> LOCKED field via reflection
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);
        // Force the lock to be true
        locked.set(true);
        try {
            final boolean[] supplierCalled2 = {false};
            Supplier<String> supplier2 = () -> {
                supplierCalled2[0] = true;
                // The lock must stay true (no re‑locking)
                assertTrue("Lock must stay true while supplier runs", SecretKeys.isLocked());
                return "secondResult";
            };

            String result2 = SecretKeys.doLocked(supplier2);
            assertTrue("Second supplier must have been called", supplierCalled2[0]);
            assertEquals("secondResult", result2);
            // The lock should still be true after the call because we entered already locked state
            assertTrue("Lock must remain true after doLocked when already locked", SecretKeys.isLocked());
        } finally {
            // Clean up: reset the lock to false for any subsequent tests
            locked.set(false);
        }
    }
}
