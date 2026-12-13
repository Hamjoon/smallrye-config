package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;
import java.lang.reflect.Field;

public class SecretKeys_doLocked_5_SBTest {

    @Test
    public void testDoLocked() throws Exception {
        // --------------------------------------------------------------------
        // Helper to access the private ThreadLocal<Boolean> LOCKED field
        // --------------------------------------------------------------------
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lockThreadLocal = (ThreadLocal<Boolean>) lockField.get(null);

        // Ensure we start from an unlocked state
        lockThreadLocal.set(Boolean.FALSE);
        assertFalse("Pre‑condition: SecretKeys should not be locked", SecretKeys.isLocked());

        // --------------------------------------------------------------------
        // 1️⃣ When not locked: doLocked must lock, invoke supplier, then unlock
        // --------------------------------------------------------------------
        AtomicBoolean supplierSeenLock = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            // Supplier should see the lock as active
            supplierSeenLock.set(SecretKeys.isLocked());
            return "unlocked-result";
        };

        String result = SecretKeys.doLocked(supplier);
        assertEquals("unlocked-result", result);
        assertTrue("Supplier should have observed the lock being true", supplierSeenLock.get());
        assertFalse("After doLocked returns, lock must be cleared", SecretKeys.isLocked());

        // --------------------------------------------------------------------
        // 2️⃣ When already locked: doLocked must NOT change the lock state
        // --------------------------------------------------------------------
        // Manually set the lock to true to simulate a re‑entrant call
        lockThreadLocal.set(Boolean.TRUE);
        assertTrue("Pre‑condition: SecretKeys should be locked", SecretKeys.isLocked());

        supplierSeenLock.set(false);
        Supplier<String> reentrantSupplier = () -> {
            // Supplier should still see the lock as true
            supplierSeenLock.set(SecretKeys.isLocked());
            return "locked-result";
        };

        String reentrantResult = SecretKeys.doLocked(reentrantSupplier);
        assertEquals("locked-result", reentrantResult);
        assertTrue("Supplier should have observed the lock being true in re‑entrant case", supplierSeenLock.get());
        assertTrue("Lock must remain true after re‑entrant doLocked", SecretKeys.isLocked());

        // Clean up: reset lock for any other tests
        lockThreadLocal.set(Boolean.FALSE);
    }
}
