package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /**
     * Helper that uses reflection to directly manipulate the private {@code LOCKED}
     * {@link ThreadLocal}.  This is required only for setting up the initial
     * lock state for some tests – the public API of {@link SecretKeys} is
     * exercised for all behaviours under test.
     */
    private void setLockState(Boolean value) throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> threadLocal = (ThreadLocal<Boolean>) field.get(null);
        if (value == null) {
            threadLocal.remove();
        } else {
            threadLocal.set(value);
        }
    }

    /** Clears any thread‑local lock state after each test so they are independent. */
    @After
    public void clearLockState() throws Exception {
        setLockState(null);
    }

    @Test
    public void testDefaultIsLocked() {
        // No explicit state – the ThreadLocal is null, which is interpreted as locked.
        assertTrue("By default SecretKeys should be locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenInitiallyLocked() throws Exception {
        // Initial state: locked (default)
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean insideSupplier = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier the lock must be *unlocked* (false)
            insideSupplier.set(!SecretKeys.isLocked());
            return "unlockedResult";
        });

        assertEquals("unlockedResult", result);
        assertTrue("Inside the supplier we expected the lock to be cleared", insideSupplier.get());

        // After the call the original locked state must be restored.
        assertTrue("Lock state must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenInitiallyUnlocked() throws Exception {
        // Manually set the thread‑local to false (unlocked)
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());

        final AtomicBoolean insideSupplier = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // The supplier should see the same unlocked state – doUnlocked must not
            // modify it because isLocked() is already false.
            insideSupplier.set(!SecretKeys.isLocked());
            return "stillUnlocked";
        });

        assertEquals("stillUnlocked", result);
        assertTrue("Inside the supplier we expected the lock to stay unlocked", insideSupplier.get());

        // The lock state must remain unchanged after the call.
        assertFalse("Lock state must stay unlocked after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyUnlocked() throws Exception {
        // Start in unlocked state.
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());

        final AtomicBoolean insideSupplier = new AtomicBoolean(false);
        String result = SecretKeys.doLocked(() -> {
            // Inside the supplier the lock must be true.
            insideSupplier.set(SecretKeys.isLocked());
            return "lockedResult";
        });

        assertEquals("lockedResult", result);
        assertTrue("Inside the supplier we expected the lock to be true", insideSupplier.get());

        // After execution the original unlocked state must be restored.
        assertFalse("Lock state must be restored to unlocked after doLocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyLocked() throws Exception {
        // Default state is locked.
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean insideSupplier = new AtomicBoolean(false);
        String result = SecretKeys.doLocked(() -> {
            // Since we are already locked, the method must not change the state.
            insideSupplier.set(SecretKeys.isLocked());
            return "stillLocked";
        });

        assertEquals("stillLocked", result);
        assertTrue("Inside the supplier we expected the lock to stay locked", insideSupplier.get());

        // State must still be locked afterwards.
        assertTrue("Lock state must stay locked after doLocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnable() throws Exception {
        // Default locked state.
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean ran = new AtomicBoolean(false);
        final AtomicBoolean unlockedDuringRun = new AtomicBoolean(false);

        SecretKeys.doUnlocked(() -> {
            ran.set(true);
            // The lock should be cleared for the duration of the runnable.
            unlockedDuringRun.set(!SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", ran.get());
        assertTrue("Lock should be cleared during runnable execution", unlockedDuringRun.get());

        // After execution we must be back to the original (locked) state.
        assertTrue("Lock must be restored to locked after runnable", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnable() throws Exception {
        // Start unlocked.
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());

        final AtomicBoolean ran = new AtomicBoolean(false);
        final AtomicBoolean lockedDuringRun = new AtomicBoolean(false);

        SecretKeys.doLocked(() -> {
            ran.set(true);
            // The lock should be true while the runnable runs.
            lockedDuringRun.set(SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", ran.get());
        assertTrue("Lock should be true during runnable execution", lockedDuringRun.get());

        // After execution we must be back to the original unlocked state.
        assertFalse("Lock must be restored to unlocked after runnable", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedSupplierExceptionRestoresLock() throws Exception {
        // Ensure we start in the default locked state.
        assertTrue(SecretKeys.isLocked());

        try {
            SecretKeys.doUnlocked((Supplier<String>) () -> {
                // Inside the supplier the lock is cleared.
                assertFalse("Lock must be cleared inside supplier before exception", SecretKeys.isLocked());
                throw new IllegalStateException("boom");
            });
            fail("Exception should have propagated");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }

        // After the exception the lock must be back to its original state.
        assertTrue("Lock must be restored after exception in doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierExceptionRestoresLock() throws Exception {
        // Start unlocked.
        setLockState(Boolean.FALSE);
        assertFalse(SecretKeys.isLocked());

        try {
            SecretKeys.doLocked((Supplier<String>) () -> {
                // Inside the supplier the lock is set to true.
                assertTrue("Lock must be true inside supplier before exception", SecretKeys.isLocked());
                throw new IllegalArgumentException("oops");
            });
            fail("Exception should have propagated");
        } catch (IllegalArgumentException e) {
            assertEquals("oops", e.getMessage());
        }

        // After the exception the original unlocked state must be restored.
        assertFalse("Lock must be restored after exception in doLocked", SecretKeys.isLocked());
    }
}
