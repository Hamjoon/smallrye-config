package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /**
     * Utility method to clear the thread‑local lock after each test.
     * The {@code LOCKED} field is private, so we use reflection.
     */
    private void clearLock() {
        try {
            Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
            lockedField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) lockedField.get(null);
            tl.remove();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @After
    public void afterEach() {
        clearLock();
    }

    /* ----------------------------------------------------------------------
     *  Public method list (extracted from the source)
     * ----------------------------------------------------------------------
     *
     *  public static boolean isLocked()
     *  public static void doUnlocked(Runnable runnable)
     *  public static <T> T doUnlocked(Supplier<T> supplier)
     *  public static void doLocked(Runnable runnable)
     *  public static <T> T doLocked(Supplier<T> supplier)
     *
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testIsLockedWhenNoLockSet() {
        // By default the ThreadLocal is empty → isLocked() should return true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenInitiallyLocked() {
        // Simulate a locked state
        setLock(true);
        assertTrue(SecretKeys.isLocked());

        AtomicBoolean insideSupplierSeenUnlocked = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // While inside the supplier the lock must be *unlocked*
            insideSupplierSeenUnlocked.set(!SecretKeys.isLocked());
            return "unlocked";
        });

        // Supplier should have run and returned its value
        assertEquals("unlocked", result);
        // Inside the supplier we observed an unlocked state
        assertTrue(insideSupplierSeenUnlocked.get());
        // After the call the lock should be back to its default (null) → isLocked() == true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedWhenAlreadyUnlocked() {
        // Simulate an unlocked state
        setLock(false);
        assertFalse(SecretKeys.isLocked());

        AtomicBoolean insideSupplierSeenLocked = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // Lock state must stay unchanged (still unlocked)
            insideSupplierSeenLocked.set(SecretKeys.isLocked());
            return "still-unlocked";
        });

        assertEquals("still-unlocked", result);
        // Inside the supplier we should still see unlocked (false)
        assertFalse(insideSupplierSeenLocked.get());
        // After the call the lock remains false (unlocked)
        assertFalse(SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenInitiallyUnlocked() {
        // Ensure we start with no lock (default unlocked → isLocked() == true)
        assertTrue(SecretKeys.isLocked());

        AtomicBoolean insideSupplierSeenLocked = new AtomicBoolean(false);
        String result = SecretKeys.doLocked(() -> {
            // While inside the supplier the lock must be *locked*
            insideSupplierSeenLocked.set(SecretKeys.isLocked());
            return "locked";
        });

        assertEquals("locked", result);
        // Inside the supplier we observed a locked state
        assertTrue(insideSupplierSeenLocked.get());
        // After the call the lock should be cleared (null) → isLocked() == true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedWhenAlreadyLocked() {
        // Simulate a locked state
        setLock(true);
        assertTrue(SecretKeys.isLocked());

        AtomicBoolean insideSupplierSeenLocked = new AtomicBoolean(false);
        String result = SecretKeys.doLocked(() -> {
            // The lock must stay true
            insideSupplierSeenLocked.set(SecretKeys.isLocked());
            return "still-locked";
        });

        assertEquals("still-locked", result);
        assertTrue(insideSupplierSeenLocked.get());
        // After the call the lock must still be true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlockedRunnableExecutes() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> ran.set(true));
        assertTrue(ran.get());
    }

    @Test
    public void testDoLockedRunnableExecutes() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> ran.set(true));
        assertTrue(ran.get());
    }

    /* ----------------------------------------------------------------------
     *  Edge‑case / exception handling tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlockedSupplierThrowsExceptionLockIsCleared() {
        setLock(true); // start locked
        assertTrue(SecretKeys.isLocked());

        RuntimeException thrown = null;
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("boom");
            });
        } catch (RuntimeException e) {
            thrown = e;
        }

        assertNotNull("Exception should propagate", thrown);
        assertTrue(thrown instanceof IllegalStateException);
        assertEquals("boom", thrown.getMessage());
        // After the exception the lock must be cleared (null → isLocked() == true)
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLockedSupplierThrowsExceptionLockIsRestored() {
        // Start unlocked (default)
        assertTrue(SecretKeys.isLocked());

        RuntimeException thrown = null;
        try {
            SecretKeys.doLocked(() -> {
                throw new IllegalArgumentException("error");
            });
        } catch (RuntimeException e) {
            thrown = e;
        }

        assertNotNull(thrown);
        assertTrue(thrown instanceof IllegalArgumentException);
        assertEquals("error", thrown.getMessage());
        // After the exception the lock must be reset to false (removed) → isLocked() == true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoUnlockedCalls() {
        // Outer call starts locked
        setLock(true);
        assertTrue(SecretKeys.isLocked());

        AtomicReference<String> innerResult = new AtomicReference<>();
        String outerResult = SecretKeys.doUnlocked(() -> {
            // Inside outer unlocked block, lock is false
            assertFalse(SecretKeys.isLocked());

            // Nested call should **not** change the lock state because we are already unlocked
            innerResult.set(SecretKeys.doUnlocked(() -> {
                // Still unlocked
                assertFalse(SecretKeys.isLocked());
                return "inner";
            }));
            return "outer";
        });

        assertEquals("outer", outerResult);
        assertEquals("inner", innerResult.get());
        // After both calls the lock is cleared (null) → isLocked() == true
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoLockedCalls() {
        // Start unlocked (default)
        assertTrue(SecretKeys.isLocked());

        AtomicReference<String> innerResult = new AtomicReference<>();
        String outerResult = SecretKeys.doLocked(() -> {
            // Inside outer locked block, lock is true
            assertTrue(SecretKeys.isLocked());

            // Nested call should see already locked and therefore not toggle the flag
            innerResult.set(SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked());
                return "inner";
            }));
            return "outer";
        });

        assertEquals("outer", outerResult);
        assertEquals("inner", innerResult.get());
        // After both calls the lock is cleared (null) → isLocked() == true
        assertTrue(SecretKeys.isLocked());
    }

    /* ----------------------------------------------------------------------
     *  Helper methods for test setup
     * ---------------------------------------------------------------------- */

    /**
     * Directly set the thread‑local lock to the given value using reflection.
     *
     * @param locked true → locked, false → unlocked
     */
    private void setLock(boolean locked) {
        try {
            Field lockedField = SecretKeys.class.getDeclaredField("LOCKED");
            lockedField.setAccessible(true);
            @SuppressWarnings("unchecked")
            ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) lockedField.get(null);
            tl.set(locked);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
