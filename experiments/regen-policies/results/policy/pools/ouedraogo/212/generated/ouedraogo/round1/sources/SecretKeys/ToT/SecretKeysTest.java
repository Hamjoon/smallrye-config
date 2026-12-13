package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecretKeys}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Default lock state (ThreadLocal initially {@code null})</li>
 *   <li>Both branches of {@code doUnlocked} and {@code doLocked}</li>
 *   <li>Correct restoration of the lock flag after normal execution</li>
 *   <li>Correct restoration of the lock flag after an exception is thrown</li>
 *   <li>Nested calls that exercise the “already unlocked/locked” paths</li>
 *   <li>Return values from {@code Supplier}s (including {@code null})</li>
 *   <li>Thread‑local isolation (a second thread sees the default state)</li>
 * </ul>
 *
 * <p>Only the public API of {@link SecretKeys} is used – no reflection or mocking of internal
 * {@code ThreadLocal} state.</p>
 */
public class SecretKeysTest {

    /**
     * By default the {@code ThreadLocal} is {@code null}; {@code isLocked()} treats this as locked.
     */
    @Test
    public void testDefaultIsLocked() {
        assertTrue("Initially the secret keys should be locked", SecretKeys.isLocked());
    }

    /**
     * When the current thread is locked, {@code doUnlocked(Runnable)} should temporarily set the
     * lock to {@code false} for the duration of the runnable and restore the original state
     * afterwards.
     */
    @Test
    public void testDoUnlockedFromLockedState() {
        assertTrue("Pre‑condition: must start locked", SecretKeys.isLocked());

        final AtomicBoolean innerSeenUnlocked = new AtomicBoolean(false);

        SecretKeys.doUnlocked(() -> {
            // Inside the unlocked block the lock must be false
            innerSeenUnlocked.set(!SecretKeys.isLocked());
            // No exception – just return
        });

        // Inside the runnable we observed the unlocked state
        assertTrue("Runnable should have observed an unlocked state", innerSeenUnlocked.get());

        // After the call the original locked state must be restored
        assertTrue("Lock state must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    /**
     * When the current thread is already unlocked, the {@code else} branch of {@code doUnlocked}
     * must be exercised. This is achieved by nesting a second {@code doUnlocked} call inside a
     * first one – the inner call sees the thread already unlocked.
     */
    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        final AtomicBoolean innerBranchTaken = new AtomicBoolean(false);

        SecretKeys.doUnlocked(() -> {
            // First (outer) call unlocks the thread; now we are unlocked
            SecretKeys.doUnlocked(() -> {
                // Inner call should take the “already unlocked” path
                innerBranchTaken.set(!SecretKeys.isLocked()); // should still be unlocked
            });
        });

        assertTrue("Inner doUnlocked should have observed unlocked state", innerBranchTaken.get());

        // After both calls the thread must be back to the original locked state
        assertTrue("Lock state must be restored to locked after nested doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doUnlocked(Supplier)} returns the supplier's value (including {@code null})
     * and that the lock flag is correctly restored even when the supplier throws.
     */
    @Test
    public void testDoUnlockedSupplierReturnAndException() {
        // Normal return value
        String result = SecretKeys.doUnlocked(() -> "expected");
        assertEquals("Supplier value must be returned unchanged", "expected", result);
        assertTrue("Lock state must be restored after successful doUnlocked", SecretKeys.isLocked());

        // Supplier returning null
        Object nullResult = SecretKeys.doUnlocked(() -> null);
        assertNull("Supplier may legitimately return null", nullResult);
        assertTrue("Lock state must be restored after null‑returning supplier", SecretKeys.isLocked());

        // Supplier throwing an exception – lock must be restored in finally block
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Exception from supplier should propagate");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
        assertTrue("Lock state must be restored after exception in doUnlocked", SecretKeys.isLocked());
    }

    /**
     * When the thread is unlocked, {@code doLocked(Runnable)} should temporarily set the lock to
     * {@code true} for the duration of the runnable and restore the original state afterwards.
     *
     * The unlocked state is obtained by first calling {@code doUnlocked} (which clears the lock for
     * the inner block).
     */
    @Test
    public void testDoLockedFromUnlockedState() {
        // First, create an unlocked state via doUnlocked
        SecretKeys.doUnlocked(() -> {
            assertFalse("Inside outer doUnlocked we must be unlocked", SecretKeys.isLocked());

            final AtomicBoolean innerSeenLocked = new AtomicBoolean(false);
            SecretKeys.doLocked(() -> {
                // Inside the locked block the lock must be true
                innerSeenLocked.set(SecretKeys.isLocked());
            });

            assertTrue("Inner runnable should have seen a locked state", innerSeenLocked.get());

            // After the inner call we must be back to unlocked
            assertFalse("After inner doLocked we must be back to unlocked", SecretKeys.isLocked());
        });

        // After the outer block the original locked state must be restored
        assertTrue("After all nesting we must be locked again", SecretKeys.isLocked());
    }

    /**
     * When the thread is already locked, the {@code else} branch of {@code doLocked} must be taken.
     * This is exercised by calling {@code doLocked} directly (the default state is locked).
     */
    @Test
    public void testDoLockedWhenAlreadyLocked() {
        final AtomicBoolean lockSeen = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> {
            // Since we started locked, the else branch should run and the lock stays true
            lockSeen.set(SecretKeys.isLocked());
        });
        assertTrue("Runnable should have observed a locked state", lockSeen.get());

        // Ensure the lock flag is still the default locked after the call
        assertTrue("Lock state must remain locked after doLocked on already‑locked thread", SecretKeys.isLocked());
    }

    /**
     * Verify that {@code doLocked(Supplier)} returns the supplier's value (including {@code null})
     * and that the lock flag is correctly restored even when the supplier throws.
     */
    @Test
    public void testDoLockedSupplierReturnAndException() {
        // Normal return value (starting from default locked state, so else branch is taken)
        Integer result = SecretKeys.doLocked(() -> 42);
        assertEquals(Integer.valueOf(42), result);
        assertTrue("Lock state must be restored after successful doLocked", SecretKeys.isLocked());

        // Supplier returning null
        Object nullResult = SecretKeys.doLocked(() -> null);
        assertNull(nullResult);
        assertTrue("Lock state must be restored after null‑returning supplier", SecretKeys.isLocked());

        // Supplier throwing an exception – lock must be restored in finally block
        try {
            SecretKeys.doLocked(() -> {
                throw new RuntimeException("boom");
            });
            fail("Exception from supplier should propagate");
        } catch (RuntimeException e) {
            assertEquals("boom", e.getMessage());
        }
        assertTrue("Lock state must be restored after exception in doLocked", SecretKeys.isLocked());
    }

    /**
     * Ensure that the lock flag is thread‑local: a second thread sees the default locked state
     * irrespective of modifications performed in the main test thread.
     */
    @Test
    public void testThreadLocalIsolation() throws Exception {
        // In the main thread we temporarily unlock
        SecretKeys.doUnlocked(() -> {
            assertFalse("Main thread should be unlocked inside doUnlocked", SecretKeys.isLocked());

            Thread other = new Thread(() -> {
                // In a brand‑new thread the lock must be the default (locked)
                assertTrue("Other thread must start locked", SecretKeys.isLocked());

                // Changing lock state in other thread must not affect main thread
                SecretKeys.doUnlocked(() -> {
                    assertFalse("Other thread sees unlocked inside its doUnlocked", SecretKeys.isLocked());
                });

                // After the inner call the other thread must be back to locked
                assertTrue("Other thread restored to locked after its doUnlocked", SecretKeys.isLocked());
            });
            other.start();
            other.join();

            // After the other thread finishes, main thread must still be unlocked
            assertFalse("Main thread must still be unlocked after other thread completes", SecretKeys.isLocked());
        });

        // After outer block the main thread returns to locked
        assertTrue("Main thread restored to locked after outer doUnlocked", SecretKeys.isLocked());
    }

    /**
     * Verify that nested combinations of {@code doLocked} and {@code doUnlocked} correctly
     * maintain the lock flag throughout the whole call chain.
     *
     * Scenario:
     * <pre>
     *   doUnlocked {
     *       // unlocked
     *       doLocked {
     *           // locked
     *           doUnlocked {
     *               // unlocked
     *           }
     *           // locked again
     *       }
     *       // unlocked again
     *   }
     *   // finally locked
     * </pre>
     */
    @Test
    public void testNestedLockUnlockSequences() {
        final StringBuilder log = new StringBuilder();

        SecretKeys.doUnlocked(() -> {
            log.append("U1"); // unlocked
            assertFalse(SecretKeys.isLocked());

            SecretKeys.doLocked(() -> {
                log.append("L1"); // locked
                assertTrue(SecretKeys.isLocked());

                SecretKeys.doUnlocked(() -> {
                    log.append("U2"); // unlocked again
                    assertFalse(SecretKeys.isLocked());
                });

                // Back to locked after inner doUnlocked
                assertTrue(SecretKeys.isLocked());
                log.append("L2");
            });

            // Back to unlocked after inner doLocked
            assertFalse(SecretKeys.isLocked());
            log.append("U3");
        });

        // Finally back to default locked
        assertTrue(SecretKeys.isLocked());
        log.append("L3");

        assertEquals("U1L1U2L2U3L3", log.toString());
    }
}
