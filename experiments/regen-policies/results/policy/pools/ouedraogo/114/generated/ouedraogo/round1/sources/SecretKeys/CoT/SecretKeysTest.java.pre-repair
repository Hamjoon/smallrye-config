package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link SecretKeys}.
 *
 * The tests cover:
 *  – normal behaviour of all public methods,
 *  – edge‑cases such as nested locking/unlocking,
 *  – proper restoration of the thread‑local flag when exceptions are thrown.
 */
public class SecretKeysTest {

    /* ---------------------------------------------------------------------- */
    /* 1. Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsLockedWhenNotSet() {
        // The ThreadLocal is initially null for the current thread.
        assertTrue("When the ThreadLocal is not set, isLocked() should return true",
                SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenInitiallyLocked() {
        // By default the thread is "locked".
        assertTrue(SecretKeys.isLocked());

        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier the lock must be *unlocked*.
            assertFalse("Inside doUnlocked supplier the lock must be false", SecretKeys.isLocked());
            return "ok";
        });

        assertEquals("ok", result);
        // After the call the ThreadLocal must have been removed → back to default locked.
        assertTrue("After doUnlocked the lock should be restored to true", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        // Put the thread into the unlocked state.
        SecretKeys.doUnlocked(() -> {
            // This call will set the flag to false and then remove it,
            // leaving the thread unlocked for the next line.
            SecretKeys.doUnlocked(() -> {}); // no‑op just to set the state
        });
        // At this point the lock is false (unlocked)
        assertFalse(SecretKeys.isLocked());

        // Now invoke doUnlocked again – it should *not* change the flag.
        String value = SecretKeys.doUnlocked(() -> {
            assertFalse("Lock must stay false inside supplier when already unlocked", SecretKeys.isLocked());
            return "value";
        });

        assertEquals("value", value);
        // The state must still be unlocked.
        assertFalse(SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyUnlocked() {
        // First make the thread unlocked.
        SecretKeys.doUnlocked(() -> { /* leave unlocked */ });
        assertFalse(SecretKeys.isLocked());

        String result = SecretKeys.doLocked(() -> {
            // Inside the supplier the lock must be true.
            assertTrue("Inside doLocked supplier the lock must be true", SecretKeys.isLocked());
            return "locked";
        });

        assertEquals("locked", result);
        // After the call the lock must be restored to the previous (false) state.
        assertFalse("Lock should be restored to false after doLocked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Default state is locked.
        assertTrue(SecretKeys.isLocked());

        String result = SecretKeys.doLocked(() -> {
            // Inside the supplier the lock must stay true.
            assertTrue("Inside doLocked supplier the lock stays true", SecretKeys.isLocked());
            return "already-locked";
        });

        assertEquals("already-locked", result);
        // State must still be locked.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testRunnableOverloads() {
        // Runnable version of doUnlocked
        AtomicReference<Boolean> flag = new AtomicReference<>(null);
        SecretKeys.doUnlocked(() -> flag.set(SecretKeys.isLocked()));
        assertEquals(Boolean.FALSE, flag.get());

        // Runnable version of doLocked
        flag.set(null);
        SecretKeys.doLocked(() -> flag.set(SecretKeys.isLocked()));
        assertEquals(Boolean.TRUE, flag.get());
    }

    /* ---------------------------------------------------------------------- */
    /* 2. Edge‑case tests                                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNestedDoLockedInsideDoUnlocked() {
        // Outer call: doUnlocked (should make lock false inside)
        SecretKeys.doUnlocked(() -> {
            assertFalse("Outer doUnlocked should see lock == false", SecretKeys.isLocked());

            // Inner call: doLocked (should temporarily set lock true)
            SecretKeys.doLocked(() -> {
                assertTrue("Inner doLocked should see lock == true", SecretKeys.isLocked());
                return null;
            });

            // After inner call we must be back to unlocked (false)
            assertFalse("After inner doLocked we must be back to unlocked", SecretKeys.isLocked());
        });

        // After everything the default locked state must be restored.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoUnlockedInsideDoLocked() {
        // Make sure we start unlocked for the outer doLocked.
        SecretKeys.doUnlocked(() -> {
            // Outer: lock becomes true for the duration
            SecretKeys.doLocked(() -> {
                assertTrue("Outer doLocked sees lock == true", SecretKeys.isLocked());

                // Inner: doUnlocked should temporarily set lock false
                SecretKeys.doUnlocked(() -> {
                    assertFalse("Inner doUnlocked sees lock == false", SecretKeys.isLocked());
                    return null;
                });

                // After inner call lock must be true again
                assertTrue("After inner doUnlocked lock must be true again", SecretKeys.isLocked());
                return null;
            });
        });

        // Final state back to default locked.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedSupplierThrowsException() {
        // Ensure starting state is locked.
        assertTrue(SecretKeys.isLocked());

        try {
            SecretKeys.doUnlocked(() -> {
                // Inside we are unlocked; now throw.
                assertFalse(SecretKeys.isLocked());
                throw new IllegalStateException("boom");
            });
            fail("Exception expected from supplier");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }

        // After the exception the thread‑local flag must be cleared → locked again.
        assertTrue("Lock must be restored to true after exception", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierThrowsException() {
        // First make the thread unlocked.
        SecretKeys.doUnlocked(() -> { /* leave unlocked */ });
        assertFalse(SecretKeys.isLocked());

        try {
            SecretKeys.doLocked(() -> {
                // Inside we are locked.
                assertTrue(SecretKeys.isLocked());
                throw new RuntimeException("failure");
            });
            fail("Exception expected from supplier");
        } catch (RuntimeException e) {
            assertEquals("failure", e.getMessage());
        }

        // After the exception the original unlocked state must be restored.
        assertFalse("Lock must be restored to false after exception", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnableThrowsException() {
        assertTrue(SecretKeys.isLocked());

        try {
            SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked());
                throw new IllegalArgumentException("bad");
            });
            fail("Exception expected from runnable");
        } catch (IllegalArgumentException e) {
            assertEquals("bad", e.getMessage());
        }

        assertTrue("Lock must be back to true after runnable exception", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnableThrowsException() {
        // Ensure unlocked before calling.
        SecretKeys.doUnlocked(() -> { /* unlock */ });
        assertFalse(SecretKeys.isLocked());

        try {
            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked());
                throw new IllegalStateException("oops");
            });
            fail("Exception expected from runnable");
        } catch (IllegalStateException e) {
            assertEquals("oops", e.getMessage());
        }

        assertFalse("Lock must be restored to false after runnable exception", SecretKeys.isLocked());
    }

    /* ---------------------------------------------------------------------- */
    /* 3. Multiple consecutive calls – no state leakage                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConsecutiveCallsDoNotLeakState() {
        // Call doUnlocked twice in a row.
        SecretKeys.doUnlocked(() -> assertFalse(SecretKeys.isLocked()));
        SecretKeys.doUnlocked(() -> assertFalse(SecretKeys.isLocked()));
        // After both calls we must be back to default locked.
        assertTrue(SecretKeys.isLocked());

        // Call doLocked twice in a row while starting unlocked.
        SecretKeys.doUnlocked(() -> { /* unlock */ });
        assertFalse(SecretKeys.isLocked());

        SecretKeys.doLocked(() -> assertTrue(SecretKeys.isLocked()));
        SecretKeys.doLocked(() -> assertTrue(SecretKeys.isLocked()));
        // Final state must still be unlocked.
        assertFalse(SecretKeys.isLocked());
    }
}
