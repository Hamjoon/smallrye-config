package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link SecretKeys}.
 * The tests cover:
 * <ul>
 *   <li>Default lock state</li>
 *   <li>State transitions performed by {@code doUnlocked}</li>
 *   <li>State transitions performed by {@code doLocked}</li>
 *   <li>Behaviour of the {@code Runnable} overloads</li>
 *   <li>Correct restoration of the lock state even when the supplied code throws</li>
 * </ul>
 */
public class SecretKeysTest {

    /**
     * By default {@code LOCKED} is {@code null} for the current thread.
     * {@link SecretKeys#isLocked()} treats {@code null} as {@code true}.
     */
    @Test
    public void testDefaultIsLocked() {
        // No prior interaction – the thread‑local is unset.
        assertTrue("By default the lock should be considered locked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked} runs the supplier with the lock cleared,
     * returns the supplied value and restores the original state (null → locked again).
     */
    @Test
    public void testDoUnlockedWhenInitiallyLocked() {
        assertTrue("Pre‑condition: lock must be locked", SecretKeys.isLocked());

        final AtomicBoolean insideSupplierLockState = new AtomicBoolean();
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier the lock must be *unlocked*
            insideSupplierLockState.set(SecretKeys.isLocked());
            return "unlockedResult";
        });

        // Supplier observed an unlocked state
        assertFalse("Supplier should see the lock as unlocked", insideSupplierLockState.get());
        // The returned value must be propagated
        assertEquals("unlockedResult", result);
        // After the call the original (locked) state must be restored
        assertTrue("Lock must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked(Runnable)} behaves like the Supplier version
     * and that the lock state is restored even when the Runnable throws.
     */
    @Test
    public void testDoUnlockedRunnableAndExceptionHandling() {
        assertTrue("Pre‑condition: lock must be locked", SecretKeys.isLocked());

        final AtomicBoolean insideRunnableLockState = new AtomicBoolean();
        SecretKeys.doUnlocked(() -> insideRunnableLockState.set(SecretKeys.isLocked()));
        assertFalse("Runnable should see the lock as unlocked", insideRunnableLockState.get());
        assertTrue("Lock must be restored after successful runnable", SecretKeys.isLocked());

        // Exception path – the lock must still be restored
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Exception expected");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
        assertTrue("Lock must be restored after exception in doUnlocked", SecretKeys.isLocked());
    }

    /**
     * When the thread is already unlocked, {@code doUnlocked} must *not* change the state.
     * We achieve an unlocked state by first calling {@code doLocked} (which leaves the
     * thread‑local set to {@code false} after it returns).
     */
    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        // Put the thread into an unlocked state
        SecretKeys.doLocked(() -> null);
        assertFalse("Pre‑condition: lock must be unlocked", SecretKeys.isLocked());

        final AtomicBoolean insideSupplierLockState = new AtomicBoolean();
        SecretKeys.doUnlocked(() -> insideSupplierLockState.set(SecretKeys.isLocked()));

        // The supplier should still see an unlocked state
        assertFalse("Supplier should see the lock still unlocked", insideSupplierLockState.get());
        // The lock must remain unlocked after the call
        assertFalse("Lock must stay unlocked after doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked} runs the supplier with the lock set,
     * returns the supplied value and restores the original state (unlocked → locked again).
     */
    @Test
    public void testDoLockedWhenInitiallyUnlocked() {
        // Ensure we start unlocked
        SecretKeys.doLocked(() -> null);
        assertFalse("Pre‑condition: lock must be unlocked", SecretKeys.isLocked());

        final AtomicBoolean insideSupplierLockState = new AtomicBoolean();
        String result = SecretKeys.doLocked(() -> {
            // Inside the supplier the lock must be *locked*
            insideSupplierLockState.set(SecretKeys.isLocked());
            return "lockedResult";
        });

        // Supplier observed a locked state
        assertTrue("Supplier should see the lock as locked", insideSupplierLockState.get());
        // The returned value must be propagated
        assertEquals("lockedResult", result);
        // After the call the original (unlocked) state must be restored
        assertFalse("Lock must be restored to unlocked after doLocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked(Runnable)} behaves like the Supplier version
     * and that the lock state is restored even when the Runnable throws.
     */
    @Test
    public void testDoLockedRunnableAndExceptionHandling() {
        // Ensure we start unlocked
        SecretKeys.doLocked(() -> null);
        assertFalse("Pre‑condition: lock must be unlocked", SecretKeys.isLocked());

        final AtomicBoolean insideRunnableLockState = new AtomicBoolean();
        SecretKeys.doLocked(() -> insideRunnableLockState.set(SecretKeys.isLocked()));
        assertTrue("Runnable should see the lock as locked", insideRunnableLockState.get());
        assertFalse("Lock must be restored after successful runnable", SecretKeys.isLocked());

        // Exception path – the lock must still be restored
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("boom");
            });
            fail("Exception expected");
        } catch (IllegalArgumentException e) {
            assertEquals("boom", e.getMessage());
        }
        assertFalse("Lock must be restored after exception in doLocked", SecretKeys.isLocked());
    }

    /**
     * When the thread is already locked, {@code doLocked} must *not* change the state.
     */
    @Test
    public void testDoLockedWhenAlreadyLocked() {
        assertTrue("Pre‑condition: lock must be locked", SecretKeys.isLocked());

        final AtomicBoolean insideSupplierLockState = new AtomicBoolean();
        SecretKeys.doLocked(() -> insideSupplierLockState.set(SecretKeys.isLocked()));

        // The supplier should still see a locked state
        assertTrue("Supplier should see the lock still locked", insideSupplierLockState.get());
        // The lock must remain locked after the call
        assertTrue("Lock must stay locked after doLocked", SecretKeys.isLocked());
    }

    /**
     * Verify that the thread‑local cleanup performed by {@code doUnlocked}
     * removes the entry (so that subsequent calls treat the state as the default
     * locked state) even when the lock was previously set to {@code false}.
     */
    @Test
    public void testDoUnlockedRemovesThreadLocalEntry() {
        // Put the thread into an unlocked state
        SecretKeys.doLocked(() -> null);
        assertFalse("Pre‑condition: lock must be unlocked", SecretKeys.isLocked());

        // Call doUnlocked – it should temporarily set the lock to false,
        // then remove the entry entirely.
        SecretKeys.doUnlocked(() -> null);

        // After removal the default logic (null → locked) applies
        assertTrue("After doUnlocked the lock should be considered locked again", SecretKeys.isLocked());
    }

    /**
     * Ensure that nested calls behave correctly: an inner {@code doUnlocked}
     * should see the lock as unlocked even if the outer call already unlocked it.
     */
    @Test
    public void testNestedDoUnlockedCalls() {
        // Start from the default locked state
        assertTrue(SecretKeys.isLocked());

        SecretKeys.doUnlocked(() -> {
            assertFalse("Outer doUnlocked should see unlocked state", SecretKeys.isLocked());

            // Nested call – the lock is already unlocked, so it must stay unlocked
            SecretKeys.doUnlocked(() -> {
                assertFalse("Nested doUnlocked should also see unlocked state", SecretKeys.isLocked());
                return null;
            });
            return null;
        });

        // After outer call finishes the original locked state must be restored
        assertTrue("Lock must be restored after nested doUnlocked calls", SecretKeys.isLocked());
    }

    /**
     * Ensure that nested calls with {@code doLocked} work symmetrically.
     */
    @Test
    public void testNestedDoLockedCalls() {
        // Put the thread into an unlocked state first
        SecretKeys.doLocked(() -> null);
        assertFalse(SecretKeys.isLocked());

        SecretKeys.doLocked(() -> {
            assertTrue("Outer doLocked should see locked state", SecretKeys.isLocked());

            // Nested call – already locked, should stay locked
            SecretKeys.doLocked(() -> {
                assertTrue("Nested doLocked should also see locked state", SecretKeys.isLocked());
                return null;
            });
            return null;
        });

        // After outer call finishes the original unlocked state must be restored
        assertFalse("Lock must be restored after nested doLocked calls", SecretKeys.isLocked());
    }
}
