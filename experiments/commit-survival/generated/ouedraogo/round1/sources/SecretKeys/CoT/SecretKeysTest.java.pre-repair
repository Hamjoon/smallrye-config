package io.smallrye.config;

import org.junit.Test;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SecretKeysTest {

    /*** 1. List of public methods ***/
    // public static boolean isLocked()
    // public static void doUnlocked(Runnable runnable)
    // public static <T> T doUnlocked(Supplier<T> supplier)
    // public static void doLocked(Runnable runnable)
    // public static <T> T doLocked(Supplier<T> supplier)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testIsLockedDefaultIsTrue() {
        // When no thread‑local value has been set, isLocked() should return true.
        assertTrue("Default state should be locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedSupplierWhenInitiallyLocked() {
        // The supplier should see the lock cleared (false) while executing.
        Boolean innerLockState = SecretKeys.doUnlocked(() -> SecretKeys.isLocked());
        assertFalse("Inside doUnlocked supplier the lock must be false", innerLockState);
        // After execution the original state (locked) must be restored.
        assertTrue("After doUnlocked the lock must be restored to true", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnableWhenInitiallyLocked() {
        AtomicBoolean observed = new AtomicBoolean(true);
        SecretKeys.doUnlocked(() -> observed.set(SecretKeys.isLocked()));
        assertFalse("Runnable executed inside doUnlocked must see lock as false", observed.get());
        // Original state restored
        assertTrue("Lock must be true after doUnlocked Runnable", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierWhenInitiallyUnlocked() {
        // First create an unlocked context using doUnlocked
        SecretKeys.doUnlocked(() -> {
            assertFalse("Inside outer doUnlocked the lock must be false", SecretKeys.isLocked());

            // Now invoke doLocked – it should set the lock to true for the duration of the supplier
            Boolean innerLockState = SecretKeys.doLocked(() -> SecretKeys.isLocked());
            assertTrue("Inside doLocked supplier the lock must be true", innerLockState);

            // After the supplier returns we are still in the outer unlocked context
            assertFalse("After doLocked supplier we must be back to unlocked", SecretKeys.isLocked());

            return null;
        });
        // After outer doUnlocked finishes, lock returns to default (true)
        assertTrue("After outer doUnlocked finishes lock must be true", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnableWhenInitiallyUnlocked() {
        SecretKeys.doUnlocked(() -> {
            AtomicBoolean observed = new AtomicBoolean(false);
            SecretKeys.doLocked(() -> observed.set(SecretKeys.isLocked()));
            assertTrue("Runnable inside doLocked must see lock as true", observed.get());
            // Back to unlocked after doLocked Runnable
            assertFalse("After doLocked Runnable we must be back to unlocked", SecretKeys.isLocked());
        });
        // Back to default locked
        assertTrue("After outer doUnlocked finishes lock must be true", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierWhenAlreadyLocked() {
        // Default state is locked, so doLocked should not change it.
        Boolean innerLockState = SecretKeys.doLocked(() -> SecretKeys.isLocked());
        assertTrue("When already locked, doLocked supplier must see lock as true", innerLockState);
        // State must still be locked afterwards
        assertTrue("Lock must remain true after doLocked when already locked", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnableWhenAlreadyLocked() {
        AtomicBoolean observed = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> observed.set(SecretKeys.isLocked()));
        assertTrue("Runnable inside doLocked when already locked must see lock true", observed.get());
        assertTrue("Lock must stay true after doLocked Runnable", SecretKeys.isLocked());
    }

    /*** 3. Edge cases & exception handling ***/

    @Test(expected = RuntimeException.class)
    public void testDoUnlockedSupplierExceptionPropagatesAndRestoresLock() {
        // The supplier throws; we expect the exception to propagate.
        try {
            SecretKeys.doUnlocked(() -> {
                throw new RuntimeException("forced");
            });
        } finally {
            // After the exception the thread‑local must be cleared, therefore isLocked() returns true.
            assertTrue("After exception in doUnlocked, lock must be restored to true", SecretKeys.isLocked());
        }
    }

    @Test
    public void testDoUnlockedRunnableExceptionPropagatesAndRestoresLock() {
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("forced");
            });
            fail("Exception should have propagated");
        } catch (IllegalStateException e) {
            // expected
        }
        // Verify lock state after exception
        assertTrue("Lock must be true after exception in doUnlocked Runnable", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierExceptionPropagatesAndRestoresLockWhenInitiallyUnlocked() {
        // Run inside an unlocked context so we can verify that the temporary lock is cleared.
        SecretKeys.doUnlocked(() -> {
            try {
                SecretKeys.doLocked(() -> {
                    throw new RuntimeException("forced");
                });
                fail("Exception should have propagated");
            } catch (RuntimeException e) {
                // expected
                assertEquals("forced", e.getMessage());
            }
            // After the exception the lock must be back to false (unlocked) because we are still inside the outer doUnlocked.
            assertFalse("After exception in doLocked, lock must be false (still unlocked)", SecretKeys.isLocked());
        });
        // After outer doUnlocked finishes, default state is locked again.
        assertTrue("After outer doUnlocked finishes lock must be true", SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedRunnableExceptionPropagatesAndRestoresLockWhenInitiallyUnlocked() {
        SecretKeys.doUnlocked(() -> {
            try {
                SecretKeys.doLocked(() -> {
                    throw new IllegalArgumentException("forced");
                });
                fail("Exception should have propagated");
            } catch (IllegalArgumentException e) {
                // expected
            }
            assertFalse("After exception in doLocked Runnable, lock must be false (still unlocked)", SecretKeys.isLocked());
        });
        assertTrue("After outer doUnlocked finishes lock must be true", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoUnlockedCallsDoNotInterfere() {
        // Outer doUnlocked makes the lock false, inner doUnlocked should see lock false as well.
        SecretKeys.doUnlocked(() -> {
            assertFalse("Outer doUnlocked should see lock false", SecretKeys.isLocked());

            SecretKeys.doUnlocked(() -> {
                assertFalse("Inner doUnlocked should also see lock false", SecretKeys.isLocked());
                return null;
            });

            assertFalse("After inner doUnlocked we are still in outer unlocked context", SecretKeys.isLocked());
            return null;
        });
        // Back to default locked
        assertTrue("After nested doUnlocked, lock must be true", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoLockedCallsDoNotInterfere() {
        // Start in default locked context
        SecretKeys.doLocked(() -> {
            assertTrue("Outer doLocked should see lock true", SecretKeys.isLocked());

            // Inside outer locked, inner doLocked must not change the flag
            SecretKeys.doLocked(() -> {
                assertTrue("Inner doLocked must also see lock true", SecretKeys.isLocked());
                return null;
            });

            assertTrue("After inner doLocked we are still locked", SecretKeys.isLocked());
            return null;
        });
        assertTrue("After nested doLocked, lock must be true", SecretKeys.isLocked());
    }
}
