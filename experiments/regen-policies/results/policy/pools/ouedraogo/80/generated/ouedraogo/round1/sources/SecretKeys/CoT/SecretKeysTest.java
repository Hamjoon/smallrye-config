package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecretKeys}.
 *
 * The tests cover:
 *   • basic contract of each public method,
 *   • nested/re‑entrant usage,
 *   • exception handling (state restoration),
 *   • null values,
 *   • thread‑local isolation.
 */
public class SecretKeysTest {

    /* ---------------------------------------------------------------------- */
    /*  1. Basic behaviour of isLocked()                                      */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsLocked_DefaultIsTrue() {
        // No lock has been set for the current thread → should be true
        assertTrue("Default state must be locked (true)", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_WhileDoLocked() {
        // Inside doLocked the flag must be true
        Boolean inside = SecretKeys.doLocked(() -> SecretKeys.isLocked());
        assertTrue("Inside doLocked the state must be locked", inside);
    }

    @Test
    public void testIsLocked_WhileDoUnlocked() {
        // Inside doUnlocked the flag must be false
        Boolean inside = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
        assertFalse("Inside doUnlocked the state must be unlocked", inside);
    }

    /* ---------------------------------------------------------------------- */
    /*  2. doUnlocked(Runnable) – normal execution                             */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlockedRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> ran.set(true));
        assertTrue("Runnable must have been executed", ran.get());
    }

    @Test
    public void testDoUnlockedRunnable_RestoreStateAfterLocked() {
        // First lock the thread, then call doUnlocked – after the call the thread must be locked again
        SecretKeys.doLocked(() -> {
            SecretKeys.doUnlocked(() -> {}); // inner unlocked block
            // after inner block the thread should be locked again
            assertTrue("Lock must be restored after doUnlocked", SecretKeys.isLocked());
        });
    }

    @Test(expected = RuntimeException.class)
    public void testDoUnlockedRunnable_ExceptionPropagationAndStateRestoration() {
        // Inside a locked context the runnable throws; the exception must propagate
        // and the lock flag must be cleared (i.e., the thread becomes unlocked).
        SecretKeys.doLocked(() -> {
            try {
                SecretKeys.doUnlocked(() -> {
                    throw new RuntimeException("boom");
                });
                fail("Exception should have bubbled up");
            } finally {
                // The lock flag must have been cleared (unlocked) after the exception
                assertFalse("Lock must be cleared after exception in doUnlocked", SecretKeys.isLocked());
            }
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  3. doUnlocked(Supplier<T>) – basic return value                        */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlockedSupplier_ReturnsValue() {
        String result = SecretKeys.doUnlocked(() -> "hello");
        assertEquals("hello", result);
    }

    @Test
    public void testDoUnlockedSupplier_ReturnsNull() {
        Object result = SecretKeys.doUnlocked(() -> null);
        assertNull("Supplier may return null", result);
    }

    @Test
    public void testDoUnlockedSupplier_RestoreStateWhenInitiallyLocked() {
        SecretKeys.doLocked(() -> {
            // inside we are locked, call doUnlocked – after it finishes we must still be locked
            SecretKeys.doUnlocked(() -> "inner");
            assertTrue("Lock must still be true after doUnlocked", SecretKeys.isLocked());
        });
    }

    @Test
    public void testDoUnlockedSupplier_ExceptionStateRestoration() {
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("fail");
            });
            fail("Exception expected");
        } catch (IllegalStateException e) {
            // after the exception we should be in the default (unlocked) state
            assertTrue("After exception, default state must be locked (true)", SecretKeys.isLocked());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  4. doLocked(Runnable) – normal execution                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoLockedRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> ran.set(true));
        assertTrue("Runnable must have been executed", ran.get());
    }

    @Test
    public void testDoLockedRunnable_RestoreStateAfterUnlocked() {
        // When we start unlocked, after doLocked the flag must be locked again
        SecretKeys.doUnlocked(() -> {
            SecretKeys.doLocked(() -> {}); // inner locked block
            // after inner block the thread should be unlocked again
            assertFalse("Lock must be restored after doLocked", SecretKeys.isLocked());
        });
    }

    @Test(expected = RuntimeException.class)
    public void testDoLockedRunnable_ExceptionPropagationAndStateRestoration() {
        // Inside an unlocked context the runnable throws; after the call the thread must be unlocked again
        SecretKeys.doUnlocked(() -> {
            try {
                SecretKeys.doLocked(() -> {
                    throw new RuntimeException("boom");
                });
                fail("Exception should have bubbled up");
            } finally {
                // lock flag must have been cleared (unlocked)
                assertFalse("Lock must be cleared after exception in doLocked", SecretKeys.isLocked());
            }
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  5. doLocked(Supplier<T>) – basic return value                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoLockedSupplier_ReturnsValue() {
        Integer result = SecretKeys.doLocked(() -> 42);
        assertEquals(Integer.valueOf(42), result);
    }

    @Test
    public void testDoLockedSupplier_ReturnsNull() {
        Object result = SecretKeys.doLocked(() -> null);
        assertNull("Supplier may return null", result);
    }

    @Test
    public void testDoLockedSupplier_RestoreStateWhenInitiallyUnlocked() {
        SecretKeys.doUnlocked(() -> {
            // we are unlocked, call doLocked – after it finishes we must still be unlocked
            SecretKeys.doLocked(() -> "inner");
            assertFalse("Lock must still be false after doLocked", SecretKeys.isLocked());
        });
    }

    @Test
    public void testDoLockedSupplier_ExceptionStateRestoration() {
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("bad");
            });
            fail("Exception expected");
        } catch (IllegalArgumentException e) {
            // after exception we should be back to the default (unlocked) state
            assertTrue("After exception, default state must be locked (true)", SecretKeys.isLocked());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  6. Nested / re‑entrant scenarios                                         */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testNestedDoLockedInsideDoUnlocked() {
        Boolean innerState = SecretKeys.doUnlocked(() -> {
            // outer unlocked → false
            return SecretKeys.doLocked(() -> SecretKeys.isLocked());
        });
        assertTrue("Inner doLocked must see lock = true", innerState);
        // after the nested call we are back to unlocked
        assertFalse("After nested doLocked we must be unlocked", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoUnlockedInsideDoLocked() {
        Boolean innerState = SecretKeys.doLocked(() -> {
            // outer locked → true
            return SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
        });
        assertFalse("Inner doUnlocked must see lock = false", innerState);
        // after the nested call we are back to locked
        assertTrue("After nested doUnlocked we must be locked", SecretKeys.isLocked());
    }

    @Test
    public void testReentrantDoLockedWhenAlreadyLocked() {
        // Inside a locked block, calling doLocked again must not change the flag
        SecretKeys.doLocked(() -> {
            assertTrue("We start locked", SecretKeys.isLocked());
            SecretKeys.doLocked(() -> {
                // still locked
                assertTrue("Re‑entrant call must keep locked state", SecretKeys.isLocked());
                return null;
            });
            // still locked after inner call
            assertTrue("State must remain locked after re‑entrant call", SecretKeys.isLocked());
            return null;
        });
    }

    @Test
    public void testReentrantDoUnlockedWhenAlreadyUnlocked() {
        SecretKeys.doUnlocked(() -> {
            assertFalse("We start unlocked", SecretKeys.isLocked());
            SecretKeys.doUnlocked(() -> {
                assertFalse("Re‑entrant call must keep unlocked state", SecretKeys.isLocked());
                return null;
            });
            assertFalse("State must remain unlocked after re‑entrant call", SecretKeys.isLocked());
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  7. Thread‑local isolation                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testLockIsThreadLocal() throws Exception {
        CountDownLatch latch = new CountDownLatch(1);
        AtomicBoolean threadASeenLocked = new AtomicBoolean(false);
        AtomicBoolean threadBSeenLocked = new AtomicBoolean(false);

        Thread threadA = new Thread(() -> {
            // In this thread we lock the state
            SecretKeys.doLocked(() -> {
                threadASeenLocked.set(SecretKeys.isLocked()); // should be true
                latch.countDown(); // signal that we have set the flag
                // keep the thread alive a little while
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
                return null;
            });
        });

        Thread threadB = new Thread(() -> {
            try {
                // Wait until thread A has entered the locked block
                latch.await();
                // This thread has never touched SecretKeys → default state (locked == true)
                threadBSeenLocked.set(SecretKeys.isLocked());
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        });

        threadA.start();
        threadB.start();

        threadA.join();
        threadB.join();

        assertTrue("Thread A must see locked state inside doLocked", threadASeenLocked.get());
        assertTrue("Thread B must see default (locked) state, independent of Thread A", threadBSeenLocked.get());
    }
}
