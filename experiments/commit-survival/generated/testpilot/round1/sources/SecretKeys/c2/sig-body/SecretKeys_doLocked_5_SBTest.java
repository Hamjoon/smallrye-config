package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class SecretKeys_doLocked_5_SBTest {

    @Test
    public void testDoLocked() throws Exception {
        // ---------- Scenario 1: not locked ----------
        // Verify initial state is unlocked
        assertFalse("Lock should be initially false", SecretKeys.isLocked());

        final boolean[] lockSeenInsideSupplier = new boolean[1];
        Supplier<String> supplier1 = () -> {
            // capture lock state while supplier is executing
            lockSeenInsideSupplier[0] = SecretKeys.isLocked();
            return "first";
        };

        String result1 = SecretKeys.doLocked(supplier1);
        assertEquals("first", result1);
        // The supplier must have observed the lock as true
        assertTrue("Supplier should see lock as true", lockSeenInsideSupplier[0]);
        // After execution the lock must be cleared again
        assertFalse("Lock must be cleared after doLocked returns", SecretKeys.isLocked());

        // ---------- Scenario 2: already locked ----------
        // Use reflection to force the internal LOCKED flag to true
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        Object lockObj = lockField.get(null); // the ThreadLocal/AtomicBoolean instance
        Method setMethod = lockObj.getClass().getMethod("set", Object.class);
        // set the lock to true
        setMethod.invoke(lockObj, Boolean.TRUE);
        try {
            assertTrue("Lock should be forced to true", SecretKeys.isLocked());

            final boolean[] lockSeenInsideSupplier2 = new boolean[1];
            Supplier<String> supplier2 = () -> {
                lockSeenInsideSupplier2[0] = SecretKeys.isLocked();
                return "second";
            };

            String result2 = SecretKeys.doLocked(supplier2);
            assertEquals("second", result2);
            // Supplier must see the lock as true (already locked)
            assertTrue("Supplier should see lock as true when already locked", lockSeenInsideSupplier2[0]);
            // After the call the lock must remain true because we entered already‑locked state
            assertTrue("Lock must remain true after doLocked when already locked", SecretKeys.isLocked());
        } finally {
            // clean up: reset the lock to false for any subsequent tests
            Method removeMethod = lockObj.getClass().getMethod("remove");
            removeMethod.invoke(lockObj);
        }
    }
}
