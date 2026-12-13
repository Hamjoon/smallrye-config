package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecretKeys}.
 *
 * <p>The tests verify the contract of the thread‑local lock handling for the
 * {@code isLocked}, {@code doUnlocked} and {@code doLocked} methods.  All
 * public entry points are exercised, including:
 *
 * <ul>
 *   <li>default lock state</li>
 *   <li>state transitions for {@code doUnlocked}</li>
 *   <li>state transitions for {@code doLocked}</li>
 *   <li>return values from the {@code Supplier} overloads</li>
 *   <li>nested calls (locked inside unlocked and vice‑versa)</li>
 *   <li>ThreadLocal isolation across different threads</li>
 * </ul>
 *
 * No external libraries are used beyond JUnit 4 and Hamcrest, as required.
 */
public class SecretKeysTest {

    /** Helper to reset the ThreadLocal after each test – ensures isolation. */
    private void clearLock() {
        // Directly remove the ThreadLocal entry; the class does not expose it,
        // but we can achieve the same effect by calling a public method that
        // clears it in a known unlocked state.
        SecretKeys.doUnlocked(() -> {
            // No‑op – the call clears the ThreadLocal after execution.
        });
    }

    @Test
    public void testDefaultIsLocked() {
        clearLock(); // guarantee a clean start
        assertTrue("By default the lock should be considered locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnableExecutesAndResetsLock() {
        clearLock();
        AtomicBoolean runnableExecuted = new AtomicBoolean(false);
        AtomicBoolean lockSeenInside = new AtomicBoolean(false);

        SecretKeys.doUnlocked(() -> {
            runnableExecuted.set(true);
            // Inside the unlocked block the lock must be false
            lockSeenInside.set(SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", runnableExecuted.get());
        assertFalse("Lock must be false inside doUnlocked block", lockSeenInside.get());

        // After the call the ThreadLocal is removed, so isLocked() must return true again
        assertTrue("Lock must be restored (true) after doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedSupplierReturnsValue() {
        clearLock();
        Supplier<String> supplier = () -> {
            // The lock should be false while the supplier runs
            assertFalse("Lock must be false inside doUnlocked supplier", SecretKeys.isLocked());
            return "secret";
        };

        String result = SecretKeys.doUnlocked(supplier);
        assertEquals("Supplier must return the expected value", "secret", result);
        assertTrue("Lock must be true after doUnlocked completes", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenAlreadyLockedDoesNotToggle() {
        clearLock(); // start locked
        AtomicBoolean runnableExecuted = new AtomicBoolean(false);
        AtomicBoolean lockSeenInside = new AtomicBoolean(false);

        SecretKeys.doLocked(() -> {
            runnableExecuted.set(true);
            lockSeenInside.set(SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", runnableExecuted.get());
        assertTrue("Lock must remain true inside doLocked when already locked", lockSeenInside.get());
        assertTrue("Lock must stay true after doLocked when it started locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenUnlockedTogglesTemporarily() {
        // Manually unlock the thread for this test
        SecretKeys.doUnlocked(() -> {
            // Inside this block we are unlocked
            assertFalse("Lock must be false inside manual doUnlocked", SecretKeys.isLocked());

            // Now invoke doLocked – it should temporarily set the lock to true
            AtomicBoolean lockSeenInside = new AtomicBoolean(false);
            SecretKeys.doLocked(() -> {
                lockSeenInside.set(SecretKeys.isLocked());
            });

            assertTrue("Lock must be true inside doLocked block", lockSeenInside.get());
        });

        // After the outer block finishes the lock should be back to its default (true)
        assertTrue("Lock must be true after exiting the outer unlocked block", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierReturnsValue() {
        // Ensure we start unlocked to test the state‑change branch
        SecretKeys.doUnlocked(() -> {
            Supplier<Integer> supplier = () -> {
                assertTrue("Lock must be true inside doLocked supplier", SecretKeys.isLocked());
                return 42;
            };
            int value = SecretKeys.doLocked(supplier);
            assertEquals("Supplier must return the correct value", 42, value);
        });

        // After the outer unlocked block the lock returns to true
        assertTrue("Lock must be true after test", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoUnlockedInsideDoLocked() {
        clearLock(); // start locked

        AtomicBoolean outerLockSeen = new AtomicBoolean(false);
        AtomicBoolean innerLockSeen = new AtomicBoolean(false);

        SecretKeys.doLocked(() -> {
            // At this point we are locked (default path, no state change)
            outerLockSeen.set(SecretKeys.isLocked());

            // Inside the locked block we call doUnlocked – it should flip the lock to false
            SecretKeys.doUnlocked(() -> {
                innerLockSeen.set(SecretKeys.isLocked());
            });

            // After inner returns we should be back to the original locked state
            assertTrue("Lock must be true after inner doUnlocked returns", SecretKeys.isLocked());
        });

        assertTrue("Outer lock must have been true before inner call", outerLockSeen.get());
        assertFalse("Inner lock must have been false inside doUnlocked", innerLockSeen.get());
        assertTrue("Lock must be true after the whole nested operation", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoLockedInsideDoUnlocked() {
        // Start in an unlocked state
        SecretKeys.doUnlocked(() -> {
            assertFalse("Lock must be false at the start of outer doUnlocked", SecretKeys.isLocked());

            AtomicBoolean innerLockSeen = new AtomicBoolean(false);
            SecretKeys.doLocked(() -> {
                // Inside this block the lock should be true
                innerLockSeen.set(SecretKeys.isLocked());
            });

            // After inner returns we should still be unlocked
            assertFalse("Lock must be false after inner doLocked returns", SecretKeys.isLocked());
        });

        // After the outer block the lock returns to default (true)
        assertTrue("Lock must be true after outer doUnlocked finishes", SecretKeys.isLocked());
    }

    @Test
    public void testThreadLocalIsolationBetweenThreads() throws Exception {
        clearLock();

        // In the main thread we start locked
        assertTrue("Main thread should start locked", SecretKeys.isLocked());

        // In a new thread we will unlock, run something, and capture the observed state
        final AtomicBoolean childSeenLocked = new AtomicBoolean(false);
        final AtomicBoolean childReturnedLocked = new AtomicBoolean(false);

        Thread child = new Thread(() -> {
            // Child thread starts with its own ThreadLocal (null => true)
            assertTrue("Child thread should start locked", SecretKeys.isLocked());

            // Unlock in child
            SecretKeys.doUnlocked(() -> {
                childSeenLocked.set(SecretKeys.isLocked()); // should be false inside
            });

            // After unlocking, the lock must be restored to true
            childReturnedLocked.set(SecretKeys.isLocked());
        });

        child.start();
        child.join();

        assertFalse("Inside doUnlocked the child thread must see lock false", childSeenLocked.get());
        assertTrue("After doUnlocked the child thread must see lock true again", childReturnedLocked.get());

        // Ensure the main thread's lock state was never affected by the child thread
        assertTrue("Main thread lock must still be true", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedDoesNotThrowWhenAlreadyUnlocked() {
        // Manually set the lock to false and then call doUnlocked – it should just run the supplier
        SecretKeys.doUnlocked(() -> {
            // we are already unlocked here
            assertFalse("Lock should be false before nested doUnlocked", SecretKeys.isLocked());

            // Nested call; should not change the lock state
            SecretKeys.doUnlocked(() -> {
                assertFalse("Lock must stay false inside nested doUnlocked", SecretKeys.isLocked());
            });

            // After nested call we are still unlocked
            assertFalse("Lock must remain false after nested doUnlocked", SecretKeys.isLocked());
        });

        // After exiting the outer block the ThreadLocal is cleared, so lock becomes true again
        assertTrue("Lock must be true after exiting outer doUnlocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedDoesNotThrowWhenAlreadyLocked() {
        // Ensure we are in the default locked state
        assertTrue("Initial lock state must be true", SecretKeys.isLocked());

        // Call doLocked while already locked – inner block should see lock true
        SecretKeys.doLocked(() -> {
            assertTrue("Lock must be true inside doLocked when already locked", SecretKeys.isLocked());

            // Nested call; still locked
            SecretKeys.doLocked(() -> {
                assertTrue("Lock must stay true inside nested doLocked", SecretKeys.isLocked());
            });
        });

        // After the call we remain locked
        assertTrue("Lock must still be true after doLocked", SecretKeys.isLocked());
    }
}
