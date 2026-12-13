package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.SecretKeys;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link SecretKeys}.
 *
 * <p>The class under test uses a {@code ThreadLocal<Boolean>} to keep a lock flag.
 * The tests manipulate this thread‑local directly via reflection so that each
 * test can start from a known state (locked or unlocked) and verify the
 * behaviour of the public static methods.</p>
 */
public class SecretKeysTest {

    // ----------------------------------------------------------------------
    // Reflection helpers to access the private static ThreadLocal field
    // ----------------------------------------------------------------------
    private static final Field LOCKED_FIELD;

    static {
        try {
            LOCKED_FIELD = SecretKeys.class.getDeclaredField("LOCKED");
            LOCKED_FIELD.setAccessible(true);
        } catch (NoSuchFieldException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    /** Returns the {@code ThreadLocal<Boolean>} instance used by {@link SecretKeys}. */
    @SuppressWarnings("unchecked")
    private ThreadLocal<Boolean> getThreadLocal() {
        try {
            return (ThreadLocal<Boolean>) LOCKED_FIELD.get(null);
        } catch (IllegalAccessException e) {
            throw new AssertionError(e);
        }
    }

    /** Clears the thread‑local so that {@link SecretKeys#isLocked()} behaves as if it were never set. */
    @After
    public void clearThreadLocal() {
        getThreadLocal().remove();
    }

    /** Utility to force a specific lock state for the current thread. */
    private void setLockState(boolean locked) {
        // The contract of SecretKeys: true = locked, false = unlocked
        getThreadLocal().set(locked);
    }

    // ----------------------------------------------------------------------
    // Tests for isLocked()
    // ----------------------------------------------------------------------
    @Test
    public void testIsLocked_DefaultIsTrue() {
        // No value set → isLocked() should treat null as true
        assertTrue("When no flag is present, isLocked() must return true (locked)", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_ExplicitTrue() {
        setLockState(true);
        assertTrue("Explicit true flag must be reported as locked", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_ExplicitFalse() {
        setLockState(false);
        assertFalse("Explicit false flag must be reported as unlocked", SecretKeys.isLocked());
    }

    // ----------------------------------------------------------------------
    // Tests for doUnlocked(Runnable) and doUnlocked(Supplier)
    // ----------------------------------------------------------------------
    @Test
    public void testDoUnlocked_WhenInitiallyLocked_Runnable() {
        // Ensure we start in the default locked state
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean ran = new AtomicBoolean(false);
        final AtomicBoolean innerSeenUnlocked = new AtomicBoolean(false);

        SecretKeys.doUnlocked(() -> {
            ran.set(true);
            // Inside the runnable we must be in the unlocked state
            innerSeenUnlocked.set(!SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", ran.get());
        assertTrue("Inside runnable, lock must be cleared (unlocked)", innerSeenUnlocked.get());
        // After execution the thread‑local should be cleared → isLocked() returns true again
        assertTrue("After doUnlocked, the lock must be restored to default (locked)", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WhenInitiallyLocked_Supplier() {
        assertTrue(SecretKeys.isLocked());

        final AtomicReference<String> result = new AtomicReference<>();
        final AtomicBoolean innerSeenUnlocked = new AtomicBoolean(false);

        String value = SecretKeys.doUnlocked(() -> {
            // inside supplier we are unlocked
            innerSeenUnlocked.set(!SecretKeys.isLocked());
            return "secret";
        });

        result.set(value);
        assertEquals("secret", result.get());
        assertTrue("Supplier must observe unlocked state", innerSeenUnlocked.get());
        assertTrue("After doUnlocked, lock must be restored to default (locked)", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WhenAlreadyUnlocked_DoesNotToggle() {
        // Manually set unlocked state
        setLockState(false);
        assertFalse(SecretKeys.isLocked());

        final AtomicBoolean innerSeenUnlocked = new AtomicBoolean(false);
        final AtomicBoolean outerStateAfter = new AtomicBoolean(true); // placeholder

        SecretKeys.doUnlocked(() -> {
            // Inside we should still see unlocked
            innerSeenUnlocked.set(!SecretKeys.isLocked());
        });

        // After the call the state must remain unlocked (because we never removed it)
        outerStateAfter.set(!SecretKeys.isLocked());

        assertTrue("Inside doUnlocked, thread must stay unlocked", innerSeenUnlocked.get());
        assertTrue("After doUnlocked when already unlocked, state must stay unlocked", outerStateAfter.get());
    }

    // ----------------------------------------------------------------------
    // Tests for doLocked(Runnable) and doLocked(Supplier)
    // ----------------------------------------------------------------------
    @Test
    public void testDoLocked_WhenInitiallyLocked_Runnable() {
        // Default is locked
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean ran = new AtomicBoolean(false);
        final AtomicBoolean innerSeenLocked = new AtomicBoolean(false);

        SecretKeys.doLocked(() -> {
            ran.set(true);
            // Inside the runnable we must still be locked
            innerSeenLocked.set(SecretKeys.isLocked());
        });

        assertTrue("Runnable must have been executed", ran.get());
        assertTrue("Inside runnable, lock must remain true (locked)", innerSeenLocked.get());
        // After execution the flag should be restored to the original (locked)
        assertTrue("After doLocked, lock must still be true", SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenInitiallyLocked_Supplier() {
        assertTrue(SecretKeys.isLocked());

        String value = SecretKeys.doLocked(() -> {
            assertTrue("Supplier sees locked state", SecretKeys.isLocked());
            return "lockedResult";
        });

        assertEquals("lockedResult", value);
        // Ensure state unchanged after call
        assertTrue(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_WhenInitiallyUnlocked_TogglesTemporarily() {
        // Start unlocked
        setLockState(false);
        assertFalse(SecretKeys.isLocked());

        final AtomicBoolean innerSeenLocked = new AtomicBoolean(false);
        final AtomicBoolean afterState = new AtomicBoolean(true); // placeholder

        SecretKeys.doLocked(() -> {
            // Inside we should see locked == true
            innerSeenLocked.set(SecretKeys.isLocked());
        });

        // After the call we should be back to the original unlocked state
        afterState.set(!SecretKeys.isLocked());

        assertTrue("Inside doLocked, lock must be temporarily set to true", innerSeenLocked.get());
        assertTrue("After doLocked, original unlocked state must be restored", afterState.get());
    }

    @Test
    public void testDoLocked_WhenAlreadyLocked_DoesNotToggle() {
        // Explicitly locked
        setLockState(true);
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean innerSeenLocked = new AtomicBoolean(false);
        final AtomicBoolean afterState = new AtomicBoolean(false); // placeholder

        SecretKeys.doLocked(() -> {
            // Inside we still see locked
            innerSeenLocked.set(SecretKeys.isLocked());
        });

        afterState.set(SecretKeys.isLocked());

        assertTrue("Inside doLocked when already locked, state stays true", innerSeenLocked.get());
        assertTrue("After doLocked when already locked, state stays true", afterState.get());
    }

    @Test
    public void testDoLocked_SupplierReturnsValue() {
        setLockState(false); // start unlocked

        String result = SecretKeys.doLocked(() -> {
            assertTrue("Supplier should see locked state", SecretKeys.isLocked());
            return "valueFromLocked";
        });

        assertEquals("valueFromLocked", result);
        // After execution we must be back to unlocked
        assertFalse(SecretKeys.isLocked());
    }

    // ----------------------------------------------------------------------
    // Nested calls: ensure that inner calls see the correct temporary state
    // ----------------------------------------------------------------------
    @Test
    public void testNestedDoLockedAndDoUnlocked() {
        // Start in default locked state
        assertTrue(SecretKeys.isLocked());

        final AtomicBoolean outerSeenLocked = new AtomicBoolean(false);
        final AtomicBoolean innerSeenUnlocked = new AtomicBoolean(false);
        final AtomicBoolean afterState = new AtomicBoolean(true); // placeholder

        SecretKeys.doLocked(() -> {
            outerSeenLocked.set(SecretKeys.isLocked()); // should be true

            // Inside a locked block we call doUnlocked – it must temporarily clear the lock
            SecretKeys.doUnlocked(() -> {
                innerSeenUnlocked.set(!SecretKeys.isLocked()); // should be true (unlocked)
            });

            // After inner call we should still be in the locked block
            assertTrue("After inner doUnlocked, outer block must still be locked", SecretKeys.isLocked());
        });

        afterState.set(SecretKeys.isLocked()); // should be back to default (locked)

        assertTrue("Outer block must have seen locked state", outerSeenLocked.get());
        assertTrue("Inner block must have seen unlocked state", innerSeenUnlocked.get());
        assertTrue("After all nesting, state must be restored to original locked state", afterState.get());
    }

    // ----------------------------------------------------------------------
    // Verify that doUnlocked and doLocked correctly clean up the ThreadLocal
    // ----------------------------------------------------------------------
    @Test
    public void testThreadLocalIsRemovedAfterDoUnlocked() throws Exception {
        // Call doUnlocked; it should remove the ThreadLocal entry afterwards
        SecretKeys.doUnlocked(() -> { /* no‑op */ });

        // Use reflection to inspect the internal map of the ThreadLocal (implementation detail)
        ThreadLocal<Boolean> tl = getThreadLocal();
        // The ThreadLocal API does not expose a direct way to check if a value is present,
        // but calling get() after removal should return null, which our isLocked() treats as true.
        assertNull("ThreadLocal value must be cleared after doUnlocked", tl.get());
    }

    @Test
    public void testThreadLocalIsResetAfterDoLockedWhenItWasInitiallyUnlocked() throws Exception {
        // Start unlocked
        setLockState(false);
        assertFalse(SecretKeys.isLocked());

        SecretKeys.doLocked(() -> { /* no‑op */ });

        // After the call the original false flag must still be present
        ThreadLocal<Boolean> tl = getThreadLocal();
        assertEquals("ThreadLocal must be restored to original false after doLocked", Boolean.FALSE, tl.get());
    }
}
