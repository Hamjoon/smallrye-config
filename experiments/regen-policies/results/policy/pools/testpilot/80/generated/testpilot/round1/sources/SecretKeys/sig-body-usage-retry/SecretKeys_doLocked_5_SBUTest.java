package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;
import java.lang.reflect.Field;

/**
 * Tests for {@link SecretKeys#doLocked(java.util.function.Supplier)}.
 */
public class SecretKeys_doLocked_5_SBUTest {

    /**
     * Utility to manipulate the private {@code LOCKED} ThreadLocal via reflection.
     *
     * @param set true to set the lock, false to clear it
     * @throws Exception if reflection fails
     */
    private static void setLockViaReflection(boolean set) throws Exception {
        Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
        lockedField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> locked = (ThreadLocal<Boolean>) lockedField.get(null);
        if (set) {
            locked.set(Boolean.TRUE);
        } else {
            locked.remove();
        }
    }

    @Test
    public void testDoLocked() throws Exception {
        // -----------------------------------------------------------------
        // Scenario 1 – the lock is not held.  The method must set the lock,
        // invoke the supplier, then clear the lock again.
        // -----------------------------------------------------------------
        // make sure the lock is cleared
        setLockViaReflection(false); // ThreadLocal cleanup
        assertFalse("Lock should be cleared before the test", SecretKeys.isLocked());

        AtomicInteger callCount = new AtomicInteger(0);
        Supplier<String> supplier = () -> {
            callCount.incrementAndGet();
            return "unlocked";
        };

        String result = SecretKeys.doLocked(supplier);
        assertEquals("unlocked", result);
        assertEquals("Supplier must be called exactly once", 1, callCount.get());
        assertFalse("Lock must be cleared after execution", SecretKeys.isLocked());

        // -----------------------------------------------------------------
        // Scenario 2 – the lock is already held.  The method must *not*
        // modify the lock state.
        // -----------------------------------------------------------------
        // set the lock manually via reflection
        setLockViaReflection(true);
        assertTrue("Lock should be set before the second scenario", SecretKeys.isLocked());

        callCount.set(0);
        Supplier<String> lockedSupplier = () -> {
            callCount.incrementAndGet();
            return "locked";
        };

        String lockedResult = SecretKeys.doLocked(lockedSupplier);
        assertEquals("locked", lockedResult);
        assertEquals("Supplier must be called exactly once even when locked", 1, callCount.get());
        // lock must stay true
        assertTrue("Lock must remain set after execution when it was already set", SecretKeys.isLocked());

        // clean up for any other tests
        setLockViaReflection(false);
    }
}
