package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /** Helper to directly manipulate the private ThreadLocal lock state via reflection. */
    private static void setLockState(Boolean value) {
        try {
            Field field = SecretKeys.class.getDeclaredField("LOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            if (value == null) {
                tl.remove();
            } else {
                tl.set(value);
            }
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    /** Helper to read the current lock state (null is treated as “locked”). */
    private static Boolean getRawLockState() {
        try {
            Field field = SecretKeys.class.getDeclaredField("LOCKED");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            return tl.get(); // may be null
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void cleanUp() {
        // Ensure each test starts with a clean ThreadLocal state.
        setLockState(null);
    }

    @Test
    public void testIsLockedDefault() {
        // No explicit lock set → isLocked() should return true (null is treated as locked)
        assertTrue("Lock should be considered locked when ThreadLocal is null", SecretKeys.isLocked());
        assertNull("Raw ThreadLocal value should be null by default", getRawLockState());
    }

    @Test
    public void testDoUnlockedWhenInitiallyLocked() {
        // Verify that doUnlocked temporarily clears the lock.
        AtomicBoolean supplierCalled = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            supplierCalled.set(true);
            // Inside the supplier the lock must be *unlocked* (false)
            assertFalse("Lock must be false inside doUnlocked supplier", SecretKeys.isLocked());
            return "result";
        };

        String result = SecretKeys.doUnlocked(supplier);
        assertEquals("result", result);
        assertTrue("Supplier must have been executed", supplierCalled.get());

        // After execution the lock should be back to its original (locked) state.
        assertTrue("Lock must be restored to true after doUnlocked", SecretKeys.isLocked());
        assertNull("Raw ThreadLocal value must be cleared after doUnlocked", getRawLockState());
    }

    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() throws Exception {
        // Force the lock to be false before invoking doUnlocked.
        setLockState(Boolean.FALSE);
        assertFalse("Pre‑condition: lock must be false", SecretKeys.isLocked());

        AtomicBoolean supplierCalled = new AtomicBoolean(false);
        Supplier<Integer> supplier = () -> {
            supplierCalled.set(true);
            // The lock should stay false – doUnlocked must *not* change it because isLocked() is false.
            assertFalse("Lock must remain false inside supplier", SecretKeys.isLocked());
            return 42;
        };

        Integer value = SecretKeys.doUnlocked(supplier);
        assertEquals(Integer.valueOf(42), value);
        assertTrue(supplierCalled.get());

        // After the call the lock must still be false (no restoration performed).
        assertFalse("Lock must still be false after doUnlocked when it started unlocked", SecretKeys.isLocked());
        assertEquals(Boolean.FALSE, getRawLockState());
    }

    @Test
    public void testDoUnlockedRunnableVariant() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable r = () -> {
            ran.set(true);
            assertFalse("Lock must be false inside doUnlocked Runnable", SecretKeys.isLocked());
        };
        SecretKeys.doUnlocked(r);
        assertTrue("Runnable must have been executed", ran.get());
        assertTrue("Lock must be restored to true after doUnlocked(Runnable)", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyUnlocked() throws Exception {
        // Set the lock to false so that the method will acquire the lock.
        setLockState(Boolean.FALSE);
        assertFalse("Pre‑condition: lock must be false", SecretKeys.isLocked());

        AtomicBoolean supplierCalled = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            supplierCalled.set(true);
            // Inside the supplier the lock must be true (locked)
            assertTrue("Lock must be true inside doLocked supplier", SecretKeys.isLocked());
            return "locked";
        };

        String result = SecretKeys.doLocked(supplier);
        assertEquals("locked", result);
        assertTrue(supplierCalled.get());

        // After the call the lock should have been reset to false (as finally block sets false).
        assertFalse("Lock must be false after doLocked finishes", SecretKeys.isLocked());
        assertEquals(Boolean.FALSE, getRawLockState());
    }

    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Default state is locked (null → true)
        assertTrue("Pre‑condition: lock must be true", SecretKeys.isLocked());

        AtomicBoolean supplierCalled = new AtomicBoolean(false);
        Supplier<Integer> supplier = () -> {
            supplierCalled.set(true);
            // The lock must stay true – method should take the else‑branch.
            assertTrue("Lock must remain true inside supplier", SecretKeys.isLocked());
            return 7;
        };

        Integer value = SecretKeys.doLocked(supplier);
        assertEquals(Integer.valueOf(7), value);
        assertTrue(supplierCalled.get());

        // After execution the lock must still be true (no state change).
        assertTrue("Lock must still be true after doLocked when it started locked", SecretKeys.isLocked());
        assertNull("Raw ThreadLocal should remain null after no state change", getRawLockState());
    }

    @Test
    public void testDoLockedRunnableVariant() {
        // Ensure we start unlocked to exercise the lock‑acquire path.
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());

        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable r = () -> {
            ran.set(true);
            assertTrue("Lock must be true inside doLocked Runnable", SecretKeys.isLocked());
        };
        SecretKeys.doLocked(r);
        assertTrue(ran.get());

        // After the runnable finishes the lock must be reset to false.
        assertFalse("Lock must be false after doLocked(Runnable) completes", SecretKeys.isLocked());
        assertEquals(Boolean.FALSE, getRawLockState());
    }
}
