package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicBoolean;
import java.lang.reflect.Field;

public class SecretKeys_doLocked_5_SBUTest {

    @Test
    public void testDoLocked() throws Exception {
        // -----------------------------------------------------------------
        // Helper to manipulate the private LOCKED ThreadLocal
        // -----------------------------------------------------------------
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);

        // -----------------------------------------------------------------
        // Scenario 1: not locked before call
        // -----------------------------------------------------------------
        lockThreadLocal.set(Boolean.FALSE); // ensure unlocked
        assertFalse("Pre‑condition: should not be locked", SecretKeys.isLocked());

        AtomicBoolean observedDuringCall = new AtomicBoolean(false);
        Supplier<String> supplier1 = () -> {
            // Inside supplier the lock must be active
            observedDuringCall.set(SecretKeys.isLocked());
            return "ok";
        };

        String result1 = SecretKeys.doLocked(supplier1);
        assertEquals("ok", result1);
        assertTrue("Supplier should have observed the lock being true", observedDuringCall.get());
        assertFalse("Lock must be cleared after doLocked returns", SecretKeys.isLocked());

        // -----------------------------------------------------------------
        // Scenario 2: already locked before call
        // -----------------------------------------------------------------
        lockThreadLocal.set(Boolean.TRUE); // simulate already locked
        assertTrue("Pre‑condition: should be locked", SecretKeys.isLocked());

        AtomicBoolean observedDuringCall2 = new AtomicBoolean(false);
        Supplier<String> supplier2 = () -> {
            // Inside supplier the lock must still be true
            observedDuringCall2.set(SecretKeys.isLocked());
            return "alreadyLocked";
        };

        String result2 = SecretKeys.doLocked(supplier2);
        assertEquals("alreadyLocked", result2);
        assertTrue("Supplier should see the lock as true", observedDuringCall2.get());
        // The lock state must remain unchanged (still true)
        assertTrue("Lock must remain true after doLocked when it was already locked", SecretKeys.isLocked());

        // Clean up for any other tests
        lockThreadLocal.remove();
    }
}
