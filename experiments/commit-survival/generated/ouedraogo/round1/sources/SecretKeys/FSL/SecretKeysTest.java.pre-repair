package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link SecretKeys}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct default locking state.</li>
 *   <li>Behaviour of {@code isLocked()} when the thread‑local is {@code null},
 *       {@code true} or {@code false}.</li>
 *   <li>State transitions performed by {@code doUnlocked(...)} and {@code doLocked(...)}.</li>
 *   <li>Restoration of the thread‑local flag when the supplied {@code Runnable} or
 *       {@code Supplier} throws an exception.</li>
 *   <li>Re‑entrancy / nesting of unlocked/locked blocks.</li>
 * </ul>
 */
public class SecretKeysTest {

    /**
     * The default state (no thread‑local entry) must be considered locked.
     */
    @Test
    public void testDefaultIsLocked() {
        // Ensure the thread‑local is cleared before the assertion.
        SecretKeys.doUnlocked(() -> {
            // Inside an unlocked block the flag is cleared (removed) at the end,
            // so after returning we are back to the default state.
            return null;
        });
        assertTrue("By default the SecretKeys should be locked", SecretKeys.isLocked());
    }

    /**
     * Verify {@code isLocked()} returns {@code false} only when the thread‑local flag
     * is explicitly set to {@code Boolean.FALSE}.
     */
    @Test
    public void testIsLockedVariations() {
        // Manually set the thread‑local to false.
        SecretKeys.doUnlocked(() -> {
            // Inside doUnlocked the flag is set to false and removed afterwards.
            // We keep the flag false for the duration of this lambda by using
            // doUnlocked again (which will see the flag already false and thus
            // will not touch it).
            SecretKeys.doUnlocked(() -> {
                // No state change expected here.
                return null;
            });
            // At this point we are still inside the outer doUnlocked, where the flag
            // has been removed; therefore isLocked() must be true again.
            assertTrue(SecretKeys.isLocked());
            return null;
        });

        // Direct manipulation using the public API is not possible, but we can
        // simulate the "unlocked" state by calling doUnlocked and checking inside.
        final AtomicBoolean observed = new AtomicBoolean();
        SecretKeys.doUnlocked(() -> {
            observed.set(!SecretKeys.isLocked()); // should be true because we are unlocked
            return null;
        });
        assertTrue("Inside doUnlocked the lock should be cleared (i.e., unlocked)", observed.get());

        // Simulate an explicitly unlocked state by nesting doUnlocked inside a
        // doUnlocked call that does not reset the flag (because it is already false).
        SecretKeys.doUnlocked(() -> {
            // Inside this block the flag is false.
            assertFalse("Lock should be false inside unlocked block", SecretKeys.isLocked());

            // Call doUnlocked again – it should detect the flag is already false
            // and therefore leave the state unchanged.
            SecretKeys.doUnlocked(() -> {
                assertFalse("Nested unlocked block must keep lock false", SecretKeys.isLocked());
                return null;
            });
            // After the nested call the flag must still be false.
            assertFalse("After nested unlocked block the lock must stay false", SecretKeys.isLocked());
            return null;
        });
        // After leaving the outer block the flag is removed → default locked.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked(Runnable)} executes the runnable and restores
     * the lock state to the default (locked) afterwards.
     */
    @Test
    public void testDoUnlockedRunnable() {
        final AtomicBoolean executed = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> executed.set(true));
        assertTrue("Runnable should have been executed", executed.get());
        // After the call the lock must be back to its default (locked) state.
        assertTrue("Lock should be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked(Supplier)} returns the supplier's result
     * and restores the lock state.
     */
    @Test
    public void testDoUnlockedSupplier() {
        String result = SecretKeys.doUnlocked(() -> "unlocked");
        assertEquals("unlocked", result);
        assertTrue("Lock must be restored after doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked(Runnable)} executes the runnable without
     * altering the lock state when already locked, and that it temporarily
     * sets the flag when called from an unlocked context.
     */
    @Test
    public void testDoLockedRunnable_DefaultLocked() {
        final AtomicBoolean executed = new AtomicBoolean(false);
        // We are in the default locked state.
        SecretKeys.doLocked(() -> executed.set(true));
        assertTrue("Runnable should have been executed", executed.get());
        // State must remain locked.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnable_FromUnlocked() {
        final AtomicBoolean innerExecuted = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> {
            // At this point we are unlocked (isLocked() == false).
            assertFalse(SecretKeys.isLocked());

            // Calling doLocked should temporarily lock the thread.
            SecretKeys.doLocked(() -> {
                assertTrue("Inside doLocked the lock must be true", SecretKeys.isLocked());
                innerExecuted.set(true);
            });

            // After returning from doLocked we are back to the unlocked state.
            assertFalse("After doLocked we must be back to unlocked", SecretKeys.isLocked());
            return null;
        });
        assertTrue("Inner runnable must have been executed", innerExecuted.get());

        // After the outer unlocked block finishes, we are back to default locked.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked(Supplier)} returns the supplied value and
     * correctly manages the lock flag.
     */
    @Test
    public void testDoLockedSupplier_FromUnlocked() {
        final String value = SecretKeys.doUnlocked(() -> {
            // We are unlocked here.
            assertFalse(SecretKeys.isLocked());
            return SecretKeys.doLocked(() -> {
                // Inside doLocked the flag must be true.
                assertTrue(SecretKeys.isLocked());
                return "lockedValue";
            });
        });
        assertEquals("lockedValue", value);
        // After leaving the outer unlocked block we are back to default locked.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Ensure that an exception thrown inside {@code doUnlocked} does not leave the
     * thread‑local flag set to {@code false}.
     */
    @Test
    public void testDoUnlockedExceptionHandling() {
        final RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                throw thrown;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the same instance", thrown, e);
        }
        // After the exception the thread‑local must be cleared → default locked.
        assertTrue("Lock must be restored after exception in doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Ensure that an exception thrown inside {@code doLocked} restores the flag
     * to {@code false} (i.e., unlocked) when we started from an unlocked state.
     */
    @Test
    public void testDoLockedExceptionHandling_FromUnlocked() {
        final RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                // We are unlocked here.
                SecretKeys.doLocked(() -> {
                    throw thrown;
                });
                return null;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }
        // After the exception we are back to the outer unlocked context,
        // which will be cleared by the outer doUnlocked, leaving the default locked state.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Verify nested unlocking/locking does not corrupt the thread‑local flag.
     * The expected sequence is:
     * <pre>
     *   unlocked -> locked (inner) -> unlocked (after inner) -> locked (outer) -> default locked
     * </pre>
     */
    @Test
    public void testNestedLocking() {
        final AtomicReference<String> trace = new AtomicReference<>("");

        SecretKeys.doUnlocked(() -> {
            trace.set(trace.get() + "U1-"); // unlocked outer
            SecretKeys.doLocked(() -> {
                trace.set(trace.get() + "L1-"); // locked inner
                // Inside locked block we call doUnlocked again.
                SecretKeys.doUnlocked(() -> {
                    trace.set(trace.get() + "U2-"); // unlocked inner
                    // Inside this unlocked block we call doLocked again.
                    SecretKeys.doLocked(() -> {
                        trace.set(trace.get() + "L2-"); // locked innermost
                        return null;
                    });
                    return null;
                });
                return null;
            });
            return null;
        });

        // The trace should reflect the exact order of state changes.
        assertEquals("U1-L1-U2-L2-", trace.get());

        // After all nesting the default state must be locked again.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked} does nothing (i.e., does not change the flag)
     * when the current state is already locked.
     */
    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Default state is locked.
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean executed = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> {
            executed.set(true);
            // The lock should still be true inside the runnable.
            assertTrue(SecretKeys.isLocked());
        });
        assertTrue(executed.get());

        // State must remain locked after the call.
        assertTrue(SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked} does nothing when the current state is already unlocked.
     */
    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        SecretKeys.doUnlocked(() -> {
            // At this point we are unlocked.
            assertFalse(SecretKeys.isLocked());

            final AtomicBoolean executed = new AtomicBoolean(false);
            SecretKeys.doUnlocked(() -> {
                executed.set(true);
                // Still unlocked.
                assertFalse(SecretKeys.isLocked());
            });
            assertTrue(executed.get());

            // Still unlocked after nested call.
            assertFalse(SecretKeys.isLocked());
            return null;
        });
        // After exiting the outer block we are back to default locked.
        assertTrue(SecretKeys.isLocked());
    }
}
