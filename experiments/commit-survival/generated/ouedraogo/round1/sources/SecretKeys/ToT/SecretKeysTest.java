package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /** 
     * Ensure the thread‑local lock flag is cleared before each test.
     * The default state (null) should make {@code isLocked()} return {@code true}.
     */
    @Before
    public void setUp() {
        // The simplest way to clear the ThreadLocal is to invoke an unlocked block;
        // it will set the flag to false and then remove it.
        SecretKeys.doUnlocked(() -> null);
    }

    /** 
     * Ensure the thread‑local lock flag is cleared after each test
     * so that tests are independent.
     */
    @After
    public void tearDown() {
        SecretKeys.doUnlocked(() -> null);
    }

    /* ----------------------------------------------------------------------
     * Tests for isLocked()
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsLocked_DefaultState_ShouldBeTrue() {
        // No value has been set for the ThreadLocal, so result should be true.
        assertTrue("When LOCKED is null, isLocked() must return true", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_WhenSetToTrue_ShouldBeTrue() {
        // Manually set the lock flag to true using the public API.
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked());
            return null;
        });
        // After the block the flag is reset to false, but the method should still be true
        // because the finally clause sets it back to false only inside the block.
        assertTrue("After doLocked block, isLocked() should still be true (null -> true)", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_WhenSetToFalse_ShouldBeFalse() {
        // Execute an unlocked block which temporarily sets the flag to false.
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());
            return null;
        });
        // After the block the ThreadLocal is removed, which again yields true.
        assertTrue("After doUnlocked block, isLocked() should be true again", SecretKeys.isLocked());
    }

    /* ----------------------------------------------------------------------
     * Tests for doUnlocked(Runnable) and doUnlocked(Supplier)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlocked_Runnable_ExecutesWhenLocked() {
        AtomicInteger counter = new AtomicInteger(0);
        // By default we are locked, so the runnable will be executed with the lock temporarily cleared.
        SecretKeys.doUnlocked(counter::incrementAndGet);
        assertEquals("Runnable should have been executed exactly once", 1, counter.get());
        // After execution the lock flag must be removed (null) → isLocked() == true.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_Supplier_ReturnsValueAndRestoresLock() {
        // Start in unlocked state to verify that the method does NOT change the flag.
        SecretKeys.doUnlocked(() -> {
            assertFalse("Inside unlocked block, isLocked() must be false", SecretKeys.isLocked());
            String result = SecretKeys.doUnlocked(() -> "unlocked");
            assertEquals("unlocked", result);
            // The flag should still be false inside the block.
            assertFalse(SecretKeys.isLocked());
            return null;
        });

        // After the outer block the ThreadLocal is removed, so we are locked again.
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_Supplier_WhenAlreadyUnlocked_DoesNotChangeFlag() {
        // First, go to unlocked state.
        SecretKeys.doUnlocked(() -> {
            // Inside we are unlocked (false)
            assertFalse(SecretKeys.isLocked());

            // Call doUnlocked again; the method should detect that we are already unlocked
            // and simply execute the supplier without touching the ThreadLocal.
            String value = SecretKeys.doUnlocked(() -> "inner");
            assertEquals("inner", value);

            // The flag must still be false.
            assertFalse(SecretKeys.isLocked());
            return null;
        });
    }

    @Test
    public void testDoUnlocked_Runnable_ExceptionPropagatesAndLockIsCleared() {
        RuntimeException ex = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                throw ex;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Caught exception should be the same instance thrown", ex, e);
        }
        // After the exception the ThreadLocal must be removed (null → isLocked() == true)
        assertTrue(SecretKeys.isLocked());
    }

    /* ----------------------------------------------------------------------
     * Tests for doLocked(Runnable) and doLocked(Supplier)
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoLocked_Runnable_ExecutesWhenUnlocked() {
        // Ensure we start unlocked.
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());

            AtomicInteger counter = new AtomicInteger(0);
            SecretKeys.doLocked(counter::incrementAndGet);
            assertEquals("Runnable inside locked block should have run once", 1, counter.get());

            // Inside the locked block the flag must be true.
            assertTrue(SecretKeys.isLocked());

            return null;
        });

        // After exiting the outer unlocked block, the lock flag should be false again (removed).
        assertTrue(SecretKeys.isLocked()); // default state is locked (null => true)
    }

    @Test
    public void testDoLocked_Supplier_ReturnsValueAndRestoresLockState() {
        // Start unlocked.
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());

            String result = SecretKeys.doLocked(() -> "insideLocked");
            assertEquals("insideLocked", result);

            // After the supplier returns, the lock flag must be restored to false.
            assertFalse(SecretKeys.isLocked());
            return null;
        });
    }

    @Test
    public void testDoLocked_WhenAlreadyLocked_DoesNotAlterFlag() {
        // First, acquire the lock.
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked());

            // Inside a locked context, call doLocked again.
            String inner = SecretKeys.doLocked(() -> "inner");
            assertEquals("inner", inner);

            // The flag should still be true.
            assertTrue(SecretKeys.isLocked());
            return null;
        });
    }

    @Test
    public void testDoLocked_Runnable_ExceptionPropagatesAndLockRestored() {
        RuntimeException ex = new RuntimeException("boomLocked");
        // Start unlocked.
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());

            try {
                SecretKeys.doLocked(() -> {
                    throw ex;
                });
                fail("Exception should have propagated out of doLocked");
            } catch (RuntimeException e) {
                assertSame(ex, e);
            }

            // After the exception, the lock flag must have been reset to false.
            assertFalse(SecretKeys.isLocked());
            return null;
        });
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks
     * ---------------------------------------------------------------------- */

    @Test
    public void testLockStateDoesNotLeakBetweenThreads() throws Exception {
        // Main thread: default (locked)
        assertTrue(SecretKeys.isLocked());

        final Thread other = new Thread(() -> {
            // In a new thread, ThreadLocal is independent and thus null → isLocked() == true
            assertTrue(SecretKeys.isLocked());

            // Run an unlocked block and verify state inside.
            SecretKeys.doUnlocked(() -> {
                assertFalse(SecretKeys.isLocked());
            });

            // After the block, back to default locked.
            assertTrue(SecretKeys.isLocked());
        });

        other.start();
        other.join();

        // Main thread state must be unchanged.
        assertTrue(SecretKeys.isLocked());
    }
}
