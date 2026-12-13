package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link SecretKeys}.
 *
 * The tests cover:
 * <ul>
 *   <li>Default lock state and {@link SecretKeys#isLocked()} behavior.</li>
 *   <li>State transitions performed by {@code doUnlocked} and {@code doLocked} for both {@link Runnable} and {@link Supplier} variants.</li>
 *   <li>Nested calls (unlocked inside unlocked, locked inside locked, etc.).</li>
 *   <li>Correct restoration of the thread‑local lock flag when a supplier or runnable throws an exception.</li>
 *   <li>Thread‑local isolation (a new thread sees the default locked state).</li>
 * </ul>
 */
public class SecretKeysTest {

    /**
     * Ensure that each test starts with the default (locked) state.
     * The {@code doUnlocked} helper clears the thread‑local flag, leaving it {@code null},
     * which {@link SecretKeys#isLocked()} interprets as {@code true}.
     */
    @After
    public void cleanUp() {
        // Guarantees that the thread‑local flag is removed after each test.
        SecretKeys.doUnlocked(() -> null);
    }

    @Test
    public void testDefaultIsLocked() {
        // By default the ThreadLocal is null → isLocked() returns true.
        assertTrue("Default state should be locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedSupplierReturnsValueAndUnlocksDuringExecution() {
        AtomicReference<Boolean> insideLockState = new AtomicReference<>(null);
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier we expect the lock to be cleared (unlocked)
            insideLockState.set(SecretKeys.isLocked());
            return "unlockedResult";
        });

        assertEquals("unlockedResult", result);
        assertFalse("Inside supplier should see unlocked state", insideLockState.get());
        // After execution the state must be back to the default locked state.
        assertTrue("State must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnableExecutesAndRestoresState() {
        AtomicReference<Boolean> insideLockState = new AtomicReference<>(null);
        SecretKeys.doUnlocked(() -> insideLockState.set(SecretKeys.isLocked()));

        assertFalse("Runnable should see unlocked state", insideLockState.get());
        assertTrue("State must be restored to locked after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenAlreadyUnlockedDoesNotChangeState() {
        // First unlock the thread
        SecretKeys.doUnlocked(() -> {
            // Nested call while already unlocked
            SecretKeys.doUnlocked(() -> {
                // Inside nested supplier we still expect unlocked
                assertFalse("Nested doUnlocked should see unlocked state", SecretKeys.isLocked());
            });
            // Still unlocked after nested call
            assertFalse("State should remain unlocked after nested doUnlocked", SecretKeys.isLocked());
        });

        // After the outer call the thread-local flag is removed → default locked
        assertTrue("State must be restored to locked after outer doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenAlreadyLockedDoesNotChangeState() {
        // By default we are locked, so the supplier should see locked state
        AtomicReference<Boolean> insideLockState = new AtomicReference<>(null);
        SecretKeys.doLocked(() -> insideLockState.set(SecretKeys.isLocked()));

        assertTrue("doLocked should see locked state when already locked", insideLockState.get());
        // The lock flag should stay as default (null → locked)
        assertTrue("State must stay locked after doLocked when already locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenUnlockedTemporarilyLocksDuringExecution() {
        // First make the thread unlocked
        SecretKeys.doUnlocked(() -> {
            // At this point we are unlocked
            assertFalse("Thread should be unlocked before doLocked", SecretKeys.isLocked());

            AtomicReference<Boolean> insideLockState = new AtomicReference<>(null);
            String result = SecretKeys.doLocked(() -> {
                // Inside the supplier we expect the lock to be true
                insideLockState.set(SecretKeys.isLocked());
                return "lockedResult";
            });

            assertEquals("lockedResult", result);
            assertTrue("Inside supplier should see locked state", insideLockState.get());

            // After the supplier finishes we should be back to unlocked
            assertFalse("State must be restored to unlocked after doLocked", SecretKeys.isLocked());
        });

        // After leaving the outer unlocked block the thread-local flag is removed → default locked
        assertTrue("Final state must be default locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnableVariant() {
        SecretKeys.doUnlocked(() -> {
            // Ensure we start unlocked
            assertFalse(SecretKeys.isLocked());

            AtomicReference<Boolean> insideLockState = new AtomicReference<>(null);
            SecretKeys.doLocked(() -> insideLockState.set(SecretKeys.isLocked()));

            assertTrue("Runnable inside doLocked should see locked state", insideLockState.get());
            // Back to unlocked after doLocked
            assertFalse(SecretKeys.isLocked());
        });
    }

    @Test
    public void testDoUnlockedExceptionRestoresState() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                // Inside we are unlocked
                assertFalse(SecretKeys.isLocked());
                throw thrown;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the same instance", thrown, e);
        }

        // After exception the state must be restored to default locked
        assertTrue("State must be restored to locked after exception in doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedExceptionRestoresState() {
        // First unlock the thread so that doLocked will temporarily lock it
        SecretKeys.doUnlocked(() -> {
            assertFalse("Precondition: thread is unlocked", SecretKeys.isLocked());

            RuntimeException thrown = new RuntimeException("boom");
            try {
                SecretKeys.doLocked(() -> {
                    // Inside we are locked
                    assertTrue(SecretKeys.isLocked());
                    throw thrown;
                });
                fail("Exception should have propagated");
            } catch (RuntimeException e) {
                assertSame("Propagated exception must be the same instance", thrown, e);
            }

            // After exception we must be back to unlocked
            assertFalse("State must be restored to unlocked after exception in doLocked", SecretKeys.isLocked());
        });

        // After outer block the thread-local flag is cleared → default locked
        assertTrue("Final state must be default locked", SecretKeys.isLocked());
    }

    @Test
    public void testThreadLocalIsolationBetweenThreads() throws Exception {
        // Main thread is locked by default
        assertTrue(SecretKeys.isLocked());

        final AtomicReference<Boolean> childThreadState = new AtomicReference<>(null);
        Thread child = new Thread(() -> {
            // New thread sees default (null) → locked
            childThreadState.set(SecretKeys.isLocked());
        });
        child.start();
        child.join();

        assertTrue("New thread should also see locked state initially", childThreadState.get());

        // Ensure main thread state is still locked
        assertTrue("Main thread must remain locked", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoLockedInsideDoUnlockedAndViceVersa() {
        // Outer unlocked
        SecretKeys.doUnlocked(() -> {
            assertFalse("Outer should be unlocked", SecretKeys.isLocked());

            // Inside unlocked, call doLocked (will temporarily lock)
            SecretKeys.doLocked(() -> {
                assertTrue("Inner doLocked should see locked state", SecretKeys.isLocked());

                // Inside locked, call doUnlocked (will temporarily unlock)
                SecretKeys.doUnlocked(() -> {
                    assertFalse("Inner doUnlocked should see unlocked state", SecretKeys.isLocked());
                });

                // After inner doUnlocked we are back to locked
                assertTrue("Back to locked after inner doUnlocked", SecretKeys.isLocked());
            });

            // After inner doLocked we are back to unlocked
            assertFalse("Back to unlocked after inner doLocked", SecretKeys.isLocked());
        });

        // After outer block we are back to default locked
        assertTrue("Final state must be default locked", SecretKeys.isLocked());
    }
}
