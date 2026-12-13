package io.smallrye.config;

import org.junit.After;
import org.junit.Test;
import java.util.function.Supplier;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class SecretKeysTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods to manipulate the private ThreadLocal LOCKED field    */
    /* --------------------------------------------------------------------- */
    private static void setLockState(Boolean value) throws Exception {
        Field lockField = SecretKeys.class.getDeclaredField("LOCKED");
        lockField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) lockField.get(null);
        if (value == null) {
            tl.remove();
        } else {
            tl.set(value);
        }
    }

    private static void clearLockState() throws Exception {
        setLockState(null);
    }

    @After
    public void afterEach() throws Exception {
        // Ensure no test leaves the ThreadLocal polluted
        clearLockState();
    }

    /* --------------------------------------------------------------------- */
    /* 1. isLocked() – basic behaviour                                      */
    /* --------------------------------------------------------------------- */
    @Test
    public void testIsLocked_DefaultIsTrue() {
        // No value stored yet – isLocked() must treat null as true
        assertTrue("When LOCKED is null, isLocked() should return true", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_AfterExplicitUnlock() throws Exception {
        setLockState(Boolean.FALSE);
        assertFalse("When LOCKED is false, isLocked() should return false", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_AfterExplicitLock() throws Exception {
        setLockState(Boolean.TRUE);
        assertTrue("When LOCKED is true, isLocked() should return true", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 2. doUnlocked(Supplier) – normal path (initially locked)            */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoUnlocked_WhenInitiallyLocked() {
        // By default the thread is in the “locked” state (null → true)
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier the lock must be cleared
            assertFalse("Inside doUnlocked supplier the lock must be false", SecretKeys.isLocked());
            return "unlocked";
        });
        assertEquals("unlocked", result);
        // After the call the original state (locked) must be restored
        assertTrue("After doUnlocked the lock must be restored to true", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 3. doUnlocked(Supplier) – already unlocked (initial state false)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoUnlocked_WhenInitiallyUnlocked() throws Exception {
        // Force the thread‑local to false
        setLockState(Boolean.FALSE);
        String result = SecretKeys.doUnlocked(() -> {
            // The method must *not* change the lock because it is already false
            assertFalse("Lock must stay false inside supplier when already unlocked", SecretKeys.isLocked());
            return "still-unlocked";
        });
        assertEquals("still-unlocked", result);
        // The original false state must survive the call
        assertFalse("Lock must remain false after doUnlocked", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 4. doUnlocked(Supplier) – supplier throws, lock must be restored    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoUnlocked_SupplierThrowsRestoresLock() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doUnlocked(() -> {
                // inside we are unlocked
                assertFalse(SecretKeys.isLocked());
                throw thrown;
            });
            fail("Exception from supplier should propagate");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }
        // After the exception the lock must be back to its original (locked) state
        assertTrue("Lock must be restored to true after exception", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 5. doUnlocked(Runnable) – basic behaviour (delegates to Supplier)   */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoUnlockedRunnable() {
        final boolean[] ran = {false};
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());
            ran[0] = true;
        });
        assertTrue("Runnable must have been executed", ran[0]);
        assertTrue("Lock must be restored after doUnlocked(Runnable)", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 6. doUnlocked(Runnable) – null argument → NPE                        */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDoUnlockedRunnable_NullArgument() {
        SecretKeys.doUnlocked((Runnable) null);
    }

    /* --------------------------------------------------------------------- */
    /* 7. doLocked(Supplier) – when already locked (default)               */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoLocked_WhenAlreadyLocked() {
        // Default state is locked → the method should take the “else” branch
        String result = SecretKeys.doLocked(() -> {
            // lock must stay true
            assertTrue(SecretKeys.isLocked());
            return "still-locked";
        });
        assertEquals("still-locked", result);
        assertTrue("Lock must remain true after doLocked", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 8. doLocked(Supplier) – when initially unlocked (LOCKED = false)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoLocked_WhenInitiallyUnlocked() throws Exception {
        setLockState(Boolean.FALSE);
        String result = SecretKeys.doLocked(() -> {
            // Inside the supplier the lock must be true
            assertTrue("Lock must be true inside doLocked when it was false before", SecretKeys.isLocked());
            return "now-locked";
        });
        assertEquals("now-locked", result);
        // After execution the original false state must be restored
        assertFalse("Lock must be restored to false after doLocked", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 9. doLocked(Supplier) – supplier throws, lock must be restored       */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoLocked_SupplierThrowsRestoresLock() throws Exception {
        setLockState(Boolean.FALSE);
        RuntimeException thrown = new RuntimeException("boom");
        try {
            SecretKeys.doLocked(() -> {
                assertTrue(SecretKeys.isLocked());
                throw thrown;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }
        // The lock must be back to the original false value
        assertFalse("Lock must be restored to false after exception", SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 10. doLocked(Runnable) – basic behaviour (delegates to Supplier)    */
    /* --------------------------------------------------------------------- */
    @Test
    public void testDoLockedRunnable() {
        final boolean[] ran = {false};
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked());
            ran[0] = true;
        });
        assertTrue(ran[0]);
        // The default lock (true) stays true after the call
        assertTrue(SecretKeys.isLocked());
    }

    /* --------------------------------------------------------------------- */
    /* 11. doLocked(Runnable) – null argument → NPE                         */
    /* --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testDoLockedRunnable_NullArgument() {
        SecretKeys.doLocked((Runnable) null);
    }
}
