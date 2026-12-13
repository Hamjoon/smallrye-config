package io.smallrye.config;

import org.junit.After;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /* ----------------------------------------------------------------------
     * Helper methods
     * ---------------------------------------------------------------------- */
    @After
    public void cleanup() {
        // Ensure the ThreadLocal is cleared after every test so tests are independent.
        // The class does not expose a direct reset, but we can force the state to the default
        // by calling isLocked() which will leave the ThreadLocal null.
        SecretKeys.isLocked(); // triggers lazy init (null) -> true
        // Explicitly remove any leftover value (defensive)
        try {
            java.lang.reflect.Field field = SecretKeys.class.getDeclaredField("LOCKED");
            field.setAccessible(true);
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
            tl.remove();
        } catch (Exception e) {
            // Should never happen in the test environment
            throw new RuntimeException(e);
        }
    }

    /* ----------------------------------------------------------------------
     * 1. List of public methods (extracted)
     * ---------------------------------------------------------------------- */
    // public static boolean isLocked()
    // public static void doUnlocked(Runnable runnable)
    // public static <T> T doUnlocked(Supplier<T> supplier)
    // public static void doLocked(Runnable runnable)
    // public static <T> T doLocked(Supplier<T> supplier)

    /* ----------------------------------------------------------------------
     * 2. Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsLocked_DefaultsToTrue() {
        // When the ThreadLocal has never been set, isLocked() should return true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_RunnableExecutesAndLeavesLocked() {
        AtomicInteger counter = new AtomicInteger(0);
        SecretKeys.doUnlocked(() -> counter.incrementAndGet());
        assertEquals(1, counter.get());
        // After the call the lock state should be back to the default (locked)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_SupplierExecutesAndReturnsValue() {
        String result = SecretKeys.doUnlocked(() -> "secret");
        assertEquals("secret", result);
        // lock state restored
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_RunnableExecutesAndLeavesUnlocked() {
        AtomicInteger counter = new AtomicInteger(0);
        SecretKeys.doLocked(() -> counter.incrementAndGet());
        assertEquals(1, counter.get());
        // After the call the lock state should be back to the default (locked)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_SupplierExecutesAndReturnsValue() {
        Integer result = SecretKeys.doLocked(() -> 42);
        assertEquals(Integer.valueOf(42), result);
        // lock state restored
        assertTrue(SecretKeys.isLocked());
    }

    /* ----------------------------------------------------------------------
     * 3. Edge‑case & exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlocked_WhenAlreadyUnlocked_DoesNotToggleLock() {
        // Manually set the thread‑local to false (unlocked)
        SecretKeys.doUnlocked(() -> {
            // Inside this block we are already unlocked; call doUnlocked again.
            assertFalse(SecretKeys.isLocked()); // should be false
            SecretKeys.doUnlocked(() -> {
                // nested call should see unlocked state and NOT change the flag
                assertFalse(SecretKeys.isLocked());
            });
            // after nested call we are still unlocked
            assertFalse(SecretKeys.isLocked());
        });
        // After the outer call the state must be back to default (locked)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenAlreadyLocked_DoesNotToggleLock() {
        // By default we are locked; call doLocked again.
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked());
            SecretKeys.doLocked(() -> {
                // nested call should still see locked state
                assertTrue(SecretKeys.isLocked());
            });
            assertTrue(SecretKeys.isLocked());
        });
        // After the outer call the state should be back to default (locked)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_SupplierThrows_ExceptionPropagatesAndLockRestored() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                throw thrown;
            });
            fail("Exception expected");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }
        // Even after the exception the lock state must be the default (locked)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_SupplierThrows_ExceptionPropagatesAndLockRestored() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doLocked(() -> {
                throw thrown;
            });
            fail("Exception expected");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }
        // After exception we must be back to the default locked state
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_ChangesLockOnlyDuringExecution() {
        // Capture the lock state before execution
        boolean before = SecretKeys.isLocked();
        assertTrue(before); // default is locked

        SecretKeys.doUnlocked(() -> {
            // Inside the unlocked block the flag must be false
            assertFalse(SecretKeys.isLocked());
        });

        // After execution we must be back to the original state
        assertEquals(before, SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_ChangesLockOnlyDuringExecution() {
        // Capture the lock state before execution (should be true)
        boolean before = SecretKeys.isLocked();
        assertTrue(before);

        SecretKeys.doLocked(() -> {
            // Inside the locked block the flag must be true
            assertTrue(SecretKeys.isLocked());
        });

        // After execution we must be back to the original state
        assertEquals(before, SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_NestedDoLockedRestoresCorrectState() {
        // Outer unlocked -> inner locked -> back to unlocked -> outer finishes -> default locked
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked()); // unlocked

            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked()); // locked inside
            });

            // after inner locked finishes we should be back to unlocked
            assertFalse(SecretKeys.isLocked());
        });

        // final state should be default locked
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_NestedDoUnlockedRestoresCorrectState() {
        // Outer locked -> inner unlocked -> back to locked -> outer finishes -> default locked
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked()); // locked

            SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked()); // unlocked inside
            });

            // after inner unlocked finishes we should be back to locked
            assertTrue(SecretKeys.isLocked());
        });

        // final state should be default locked
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_SupplierReturnsNull() {
        Object result = SecretKeys.doLocked(() -> null);
        assertNull(result);
        // lock state restored
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_SupplierReturnsNull() {
        Object result = SecretKeys.doUnlocked(() -> null);
        assertNull(result);
        // lock state restored
        assertTrue(SecretKeys.isLocked());
    }

    /* ----------------------------------------------------------------------
     * 4. Concurrency sanity check (different threads have independent lock state)
     * ---------------------------------------------------------------------- */
    @Test
    public void testLockStateIsThreadLocal() throws Exception {
        // Main thread starts locked
        assertTrue(SecretKeys.isLocked());

        final java.util.concurrent.atomic.AtomicBoolean childSeenUnlocked = new java.util.concurrent.atomic.AtomicBoolean(false);
        Thread t = new Thread(() -> {
            // In a fresh thread the default is locked as well
            assertTrue(SecretKeys.isLocked());

            SecretKeys.doUnlocked(() -> {
                // Inside unlocked block of child thread
                assertFalse(SecretKeys.isLocked());
                childSeenUnlocked.set(true);
            });

            // After block child thread returns to default locked
            assertTrue(SecretKeys.isLocked());
        });
        t.start();
        t.join();

        assertTrue("Child thread must have observed unlocked state", childSeenUnlocked.get());

        // Main thread must still be locked
        assertTrue(SecretKeys.isLocked());
    }
}
