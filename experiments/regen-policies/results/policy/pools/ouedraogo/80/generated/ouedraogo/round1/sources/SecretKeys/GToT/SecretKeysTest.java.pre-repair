package io.smallrye.config;

// ---------------------------------------------------------------------------
// Imports
// ---------------------------------------------------------------------------
import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

// ---------------------------------------------------------------------------
// Test class
// ---------------------------------------------------------------------------
public class SecretKeysTest {

    // -----------------------------------------------------------------------
    // Reflection helpers to manipulate the private ThreadLocal LOCKED field
    // -----------------------------------------------------------------------
    private static final Field LOCKED_FIELD;

    static {
        try {
            LOCKED_FIELD = SecretKeys.class.getDeclaredField("LOCKED");
            LOCKED_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new RuntimeException(e);
        }
    }

    @SuppressWarnings("unchecked")
    private ThreadLocal<Boolean> getLockThreadLocal() {
        try {
            return (ThreadLocal<Boolean>) LOCKED_FIELD.get(null);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    private void setLockState(Boolean value) {
        ThreadLocal<Boolean> tl = getLockThreadLocal();
        if (value == null) {
            tl.remove();
        } else {
            tl.set(value);
        }
    }

    private Boolean getLockState() {
        return getLockThreadLocal().get();
    }

    // -----------------------------------------------------------------------
    // Clean‑up: make sure each test starts with a fresh thread‑local state
    // -----------------------------------------------------------------------
    @Before
    public void setUp() {
        setLockState(null);
    }

    @After
    public void tearDown() {
        setLockState(null);
    }

    // -----------------------------------------------------------------------
    // 1. Tests for isLocked()
    // -----------------------------------------------------------------------
    @Test
    public void testIsLocked_DefaultStateIsTrue() {
        // When the ThreadLocal is null, isLocked() must return true
        assertNull("ThreadLocal should be null before test", getLockState());
        assertTrue("isLocked() should be true when no value is set", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_WhenExplicitlyLocked() {
        setLockState(true);
        assertTrue("isLocked() must be true when LOCKED = true", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_WhenExplicitlyUnlocked() {
        setLockState(false);
        assertFalse("isLocked() must be false when LOCKED = false", SecretKeys.isLocked());
    }

    // -----------------------------------------------------------------------
    // 2. Tests for doUnlocked(Runnable) – basic execution
    // -----------------------------------------------------------------------
    @Test
    public void testDoUnlockedRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> ran.set(true));
        assertTrue("Runnable supplied to doUnlocked should have been executed", ran.get());
    }

    // -----------------------------------------------------------------------
    // 3. Tests for doUnlocked(Supplier<T>) – basic execution and return value
    // -----------------------------------------------------------------------
    @Test
    public void testDoUnlockedSupplier_ReturnsValue() {
        String result = SecretKeys.doUnlocked(() -> "hello");
        assertEquals("doUnlocked(Supplier) must return the supplier's value", "hello", result);
    }

    // -----------------------------------------------------------------------
    // 4. Edge‑case tests for doUnlocked when the lock is already false
    // -----------------------------------------------------------------------
    @Test
    public void testDoUnlockedWhenAlreadyUnlocked_DoesNotChangeState() {
        setLockState(false); // explicitly unlocked
        SecretKeys.doUnlocked(() -> {
            // Inside the supplier we should still see unlocked
            assertFalse("Lock should stay false inside supplier", SecretKeys.isLocked());
            return null;
        });
        // After execution the original state (false) must be preserved
        assertFalse("Lock state must remain false after doUnlocked", SecretKeys.isLocked());
    }

    // -----------------------------------------------------------------------
    // 5. doUnlocked must clean the ThreadLocal after execution (even on exception)
    // -----------------------------------------------------------------------
    @Test
    public void testDoUnlockedException_CleansThreadLocal() {
        setLockState(true); // start locked
        try {
            SecretKeys.doUnlocked(() -> {
                throw new IllegalStateException("boom");
            });
            fail("Exception should have propagated");
        } catch (IllegalStateException expected) {
            // expected
        }
        // After the call the ThreadLocal must be removed => isLocked() true (default)
        assertTrue("ThreadLocal must be removed after exception", SecretKeys.isLocked());
        assertNull("Internal ThreadLocal value must be null after exception", getLockState());
    }

    // -----------------------------------------------------------------------
    // 6. Tests for doLocked(Runnable) – basic execution
    // -----------------------------------------------------------------------
    @Test
    public void testDoLockedRunnable_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> ran.set(true));
        assertTrue("Runnable supplied to doLocked should have been executed", ran.get());
    }

    // -----------------------------------------------------------------------
    // 7. Tests for doLocked(Supplier<T>) – basic execution and return value
    // -----------------------------------------------------------------------
    @Test
    public void testDoLockedSupplier_ReturnsValue() {
        Integer result = SecretKeys.doLocked(() -> 42);
        assertEquals("doLocked(Supplier) must return the supplier's value", Integer.valueOf(42), result);
    }

    // -----------------------------------------------------------------------
    // 8. Edge‑case: doLocked when already locked – should not modify state
    // -----------------------------------------------------------------------
    @Test
    public void testDoLockedWhenAlreadyLocked_DoesNotChangeState() {
        setLockState(true); // already locked
        SecretKeys.doLocked(() -> {
            // Inside supplier we must still see locked
            assertTrue("Lock should stay true inside supplier", SecretKeys.isLocked());
            return null;
        });
        // After execution the original state (true) must be preserved
        assertTrue("Lock state must remain true after doLocked", SecretKeys.isLocked());
    }

    // -----------------------------------------------------------------------
    // 9. doLocked must reset the lock to false after execution (even on exception)
    // -----------------------------------------------------------------------
    @Test
    public void testDoLockedException_ResetsLock() {
        setLockState(false); // start unlocked
        try {
            SecretKeys.doLocked(() -> {
                throw new RuntimeException("boom");
            });
            fail("Exception should have propagated");
        } catch (RuntimeException expected) {
            // expected
        }
        // After the call the lock must be false (explicitly set by finally)
        assertFalse("Lock must be false after exception in doLocked", SecretKeys.isLocked());
        assertEquals("Internal ThreadLocal should contain Boolean.FALSE", Boolean.FALSE, getLockState());
    }

    // -----------------------------------------------------------------------
    // 10. Visibility of lock state *inside* the supplier for doLocked
    // -----------------------------------------------------------------------
    @Test
    public void testDoLockedSuppliesCorrectIntermediateState() {
        setLockState(false); // unlocked before call
        AtomicReference<Boolean> observedInside = new AtomicReference<>();
        SecretKeys.doLocked(() -> {
            observedInside.set(SecretKeys.isLocked()); // should be true while supplier runs
            return null;
        });
        assertTrue("Inside the supplier the lock must be true", observedInside.get());
        // After the call the lock must be back to false
        assertFalse("After doLocked the lock must be false again", SecretKeys.isLocked());
    }

    // -----------------------------------------------------------------------
    // 11. Nested calls – unlocked inside locked and vice‑versa
    // -----------------------------------------------------------------------
    @Test
    public void testNestedDoUnlockedInsideDoLocked() {
        setLockState(false); // start unlocked
        AtomicReference<Boolean> innerLockSeen = new AtomicReference<>();
        SecretKeys.doLocked(() -> {
            // Inside locked block
            assertTrue("Outer block should be locked", SecretKeys.isLocked());

            SecretKeys.doUnlocked(() -> {
                // Inside unlocked block
                innerLockSeen.set(SecretKeys.isLocked()); // should be false
            });

            // After inner block we are back to locked
            assertTrue("After inner doUnlocked we must be locked again", SecretKeys.isLocked());
            return null;
        });
        assertFalse("Inner block should have seen unlocked state", innerLockSeen.get());
        // Finally we are back to the original unlocked state
        assertFalse("After all nesting we must be unlocked", SecretKeys.isLocked());
    }

    @Test
    public void testNestedDoLockedInsideDoUnlocked() {
        setLockState(true); // start locked
        AtomicReference<Boolean> innerLockSeen = new AtomicReference<>();
        SecretKeys.doUnlocked(() -> {
            // Inside unlocked block
            assertFalse("Outer block should be unlocked", SecretKeys.isLocked());

            SecretKeys.doLocked(() -> {
                // Inside locked block
                innerLockSeen.set(SecretKeys.isLocked()); // should be true
                return null;
            });

            // After inner block we are back to unlocked
            assertFalse("After inner doLocked we must be unlocked again", SecretKeys.isLocked());
        });
        assertTrue("Inner block should have seen locked state", innerLockSeen.get());
        // Finally we are back to the original locked state
        assertTrue("After all nesting we must be locked", SecretKeys.isLocked());
    }
}
