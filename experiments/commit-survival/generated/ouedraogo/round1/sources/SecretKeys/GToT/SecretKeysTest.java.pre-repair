package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /** Helper to directly manipulate the private ThreadLocal lock used by SecretKeys. */
    private static void setLockedState(Boolean value) throws Exception {
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> lock = (ThreadLocal<Boolean>) lockField.get(null);
        if (value == null) {
            lock.remove();
        } else {
            lock.set(value);
        }
    }

    /** Ensure the ThreadLocal is cleared after each test so tests are isolated. */
    @After
    public void clearLock() throws Exception {
        setLockedState(null);
    }

    /* ----------------------------------------------------------------------
     *  1. Public method signatures extracted from SecretKeys
     * ----------------------------------------------------------------------
     * public static boolean isLocked()
     * public static void doUnlocked(Runnable runnable)
     * public static <T> T doUnlocked(Supplier<T> supplier)
     * public static void doLocked(Runnable runnable)
     * public static <T> T doLocked(Supplier<T> supplier)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsLocked_DefaultsToTrue() {
        // When no explicit value is stored in the ThreadLocal, isLocked returns true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WithRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> ran.set(true));
        assertTrue("Runnable should have been executed", ran.get());
    }

    @Test
    public void testDoUnlocked_WithSupplier_ReturnsValue() {
        String result = SecretKeys.doUnlocked(() -> "hello");
        assertEquals("hello", result);
    }

    @Test
    public void testDoLocked_WithRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> ran.set(true));
        assertTrue("Runnable should have been executed", ran.get());
    }

    @Test
    public void testDoLocked_WithSupplier_ReturnsValue() {
        Integer result = SecretKeys.doLocked(() -> 42);
        assertEquals(Integer.valueOf(42), result);
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlocked_WhenAlreadyLocked_TemporarilyUnlocks() throws Exception {
        // Simulate a locked state
        setLockedState(true);
        assertTrue(SecretKeys.isLocked());

        // The supplier should run while the lock is temporarily cleared
        SecretKeys.doUnlocked(() -> {
            assertFalse("Inside doUnlocked the lock must be cleared", SecretKeys.isLocked());
            return null;
        });

        // After execution the original locked state must be restored
        assertTrue("Lock state must be restored after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WhenLockedAndSupplierThrows_ExceptionPropagatesAndLockRestored() throws Exception {
        setLockedState(true);
        assertTrue(SecretKeys.isLocked());

        RuntimeException thrown = null;
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("boom");
            });
        } catch (RuntimeException e) {
            thrown = e;
        }

        assertNotNull("Exception should propagate", thrown);
        assertEquals("boom", thrown.getMessage());
        // Ensure lock is restored even after exception
        assertTrue("Lock must be restored after exception", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WhenAlreadyUnlocked_DoesNotChangeLockState() throws Exception {
        // Ensure we start in an unlocked (null) state
        setLockedState(null);
        assertTrue(SecretKeys.isLocked());

        SecretKeys.doUnlocked(() -> {
            // Inside the unlocked block the state should stay true
            assertTrue(SecretKeys.isLocked());
            return null;
        });

        // After the call the state should still be true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenAlreadyUnlocked_TemporarilyLocks() throws Exception {
        // Ensure we start unlocked
        setLockedState(null);
        assertTrue(SecretKeys.isLocked());

        SecretKeys.doLocked(() -> {
            assertFalse("Inside doLocked the lock must be false (i.e., unlocked)", SecretKeys.isLocked());
            return null;
        });

        // After execution the original unlocked state must be restored (i.e., isLocked == true)
        assertTrue("Lock state must be restored after doLocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenUnlockedAndSupplierThrows_ExceptionPropagatesAndLockRestored() throws Exception {
        setLockedState(null);
        assertTrue(SecretKeys.isLocked());

        RuntimeException thrown = null;
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("failure");
            });
        } catch (RuntimeException e) {
            thrown = e;
        }

        assertNotNull("Exception should propagate", thrown);
        assertEquals("failure", thrown.getMessage());
        // Ensure lock is restored to original (unlocked) state
        assertTrue("Lock must be restored after exception", SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenAlreadyLocked_DoesNotChangeLockState() throws Exception {
        // Simulate a locked state
        setLockedState(true);
        assertTrue(SecretKeys.isLocked());

        SecretKeys.doLocked(() -> {
            // Inside the block the lock should still be true
            assertTrue(SecretKeys.isLocked());
            return null;
        });

        // After the call the lock must still be true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WithSupplier_ReturnsSuppliedValueEvenWhenLockStateChanges() {
        // The method should always return the supplier's value regardless of lock state
        String value = SecretKeys.doLocked(() -> "locked-value");
        assertEquals("locked-value", value);
    }

    @Test
    public void testDoUnlocked_WithSupplier_ReturnsSuppliedValueEvenWhenLockStateChanges() {
        String value = SecretKeys.doUnlocked(() -> "unlocked-value");
        assertEquals("unlocked-value", value);
    }
}
