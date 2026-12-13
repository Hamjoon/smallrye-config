package io.smallrye.config;

import org.junit.After;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeysTest {

    /** Utility to read the current ThreadLocal value of {@code SecretKeys.LOCKED}. */
    private static Boolean getLockValue() throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        return tl.get();
    }

    /** Utility to clear the ThreadLocal after each test, guaranteeing isolation. */
    @After
    public void clearLock() throws Exception {
        Field field = SecretKeys.class.getDeclaredField("LOCKED");
        field.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) field.get(null);
        tl.remove();
    }

    /* ---------------------------------------------------------------------- */
    /*  isLocked()                                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIsLocked_DefaultIsLocked() {
        // No value has been set for the thread‑local yet → isLocked() should return true.
        assertTrue("When no value is present, isLocked() must be true", SecretKeys.isLocked());
    }

    @Test
    public void testIsLocked_TrueWhenExplicitlyLocked() throws Exception {
        // Inside a doLocked block the lock is true.
        SecretKeys.doLocked(() -> {
            assertTrue("Inside doLocked the lock must be true", SecretKeys.isLocked());
            // Verify the underlying ThreadLocal really holds Boolean.TRUE
            assertEquals(Boolean.TRUE, getLockValue());
            return null;
        });
    }

    @Test
    public void testIsLocked_FalseWhenExplicitlyUnlocked() throws Exception {
        // Inside a doUnlocked block the lock is false.
        SecretKeys.doUnlocked(() -> {
            assertFalse("Inside doUnlocked the lock must be false", SecretKeys.isLocked());
            // Verify the underlying ThreadLocal really holds Boolean.FALSE
            assertEquals(Boolean.FALSE, getLockValue());
            return null;
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  doUnlocked(Runnable) & doUnlocked(Supplier)                           */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoUnlocked_WhenInitiallyLocked_ExecutesSupplierAndRestoresState() throws Exception {
        // At the start the lock is "locked" (null → true)
        assertTrue(SecretKeys.isLocked());

        AtomicBoolean supplierExecuted = new AtomicBoolean(false);
        String result = SecretKeys.doUnlocked(() -> {
            // Inside the supplier we must see the lock as *unlocked*
            assertFalse("Lock must be false inside doUnlocked supplier", SecretKeys.isLocked());
            assertEquals(Boolean.FALSE, getLockValue());
            supplierExecuted.set(true);
            return "ok";
        });

        // Supplier must have run and returned its value
        assertTrue("Supplier must have been executed", supplierExecuted.get());
        assertEquals("ok", result);

        // After the call the ThreadLocal must be cleared (null) → isLocked() returns true again
        assertNull("ThreadLocal must be removed after doUnlocked", getLockValue());
        assertTrue("After doUnlocked the lock must be true again", SecretKeys.isLocked());
    }

    @Test
    public void testDoUnlocked_WhenAlreadyUnlocked_DoesNotTouchThreadLocal() throws Exception {
        // First make the thread unlocked
        SecretKeys.doUnlocked(() -> {
            // Inside first unlocked block the lock is false
            assertFalse(SecretKeys.isLocked());
            assertEquals(Boolean.FALSE, getLockValue());

            // Call doUnlocked again – it should notice we are already unlocked and NOT change the ThreadLocal
            SecretKeys.doUnlocked(() -> {
                assertFalse("Nested doUnlocked must still see lock as false", SecretKeys.isLocked());
                assertEquals(Boolean.FALSE, getLockValue());
                return null;
            });
            return null;
        });

        // After exiting the outer block the ThreadLocal must be cleared again
        assertNull(getLockValue());
    }

    @Test
    public void testDoUnlocked_RunnableVariant_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doUnlocked(() -> ran.set(true));
        assertTrue("Runnable supplied to doUnlocked must have been executed", ran.get());
    }

    @Test
    public void testDoUnlocked_ExceptionDoesNotLeakLockState() throws Exception {
        // Ensure we start in the default (locked) state
        assertTrue(SecretKeys.isLocked());

        try {
            SecretKeys.doUnlocked(() -> {
                assertFalse("Inside supplier lock must be false", SecretKeys.isLocked());
                throw new IllegalStateException("boom");
            });
            fail("Exception from supplier should propagate");
        } catch (IllegalStateException expected) {
            assertEquals("boom", expected.getMessage());
        }

        // After the exception the ThreadLocal must be removed → isLocked() returns true again
        assertNull("ThreadLocal must be cleared after exception", getLockValue());
        assertTrue(SecretKeys.isLocked());
    }

    /* ---------------------------------------------------------------------- */
    /*  doLocked(Runnable) & doLocked(Supplier)                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoLocked_WhenInitiallyUnlocked_ExecutesSupplierAndRestoresState() throws Exception {
        // First make the thread unlocked
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());

            AtomicReference<String> result = new AtomicReference<>();
            SecretKeys.doLocked(() -> {
                // Inside the supplier we must see the lock as *locked*
                assertTrue("Lock must be true inside doLocked supplier", SecretKeys.isLocked());
                assertEquals(Boolean.TRUE, getLockValue());
                result.set("locked");
                return null;
            });

            // After the inner doLocked finishes we must be back to unlocked
            assertFalse("Lock must be false after exiting doLocked", SecretKeys.isLocked());
            assertEquals(Boolean.FALSE, getLockValue());

            assertEquals("locked", result.get());
            return null;
        });

        // After exiting the outer unlocked block the ThreadLocal must be cleared again
        assertNull(getLockValue());
    }

    @Test
    public void testDoLocked_WhenAlreadyLocked_DoesNotTouchThreadLocal() throws Exception {
        // First make the thread locked
        SecretKeys.doLocked(() -> {
            assertTrue(SecretKeys.isLocked());
            assertEquals(Boolean.TRUE, getLockValue());

            // Call doLocked again – it should notice we are already locked and NOT change the ThreadLocal
            SecretKeys.doLocked(() -> {
                assertTrue("Nested doLocked must still see lock as true", SecretKeys.isLocked());
                assertEquals(Boolean.TRUE, getLockValue());
                return null;
            });
            return null;
        });

        // After exiting the outer block the lock should be false (because doLocked finally set false)
        assertEquals(Boolean.FALSE, getLockValue());
        assertFalse(SecretKeys.isLocked());
    }

    @Test
    public void testDoLocked_RunnableVariant_ExecutesRunnable() {
        AtomicBoolean ran = new AtomicBoolean(false);
        SecretKeys.doLocked(() -> ran.set(true));
        assertTrue("Runnable supplied to doLocked must have been executed", ran.get());
    }

    @Test
    public void testDoLocked_ExceptionDoesNotLeakLockState() throws Exception {
        // Ensure we start unlocked (by clearing any previous value)
        SecretKeys.doUnlocked(() -> {
            assertFalse(SecretKeys.isLocked());

            try {
                SecretKeys.doLocked(() -> {
                    assertTrue("Inside supplier lock must be true", SecretKeys.isLocked());
                    throw new RuntimeException("boom");
                });
                fail("Exception from supplier should propagate");
            } catch (RuntimeException e) {
                assertEquals("boom", e.getMessage());
            }

            // After exception the lock must be restored to the previous (unlocked) state
            assertFalse("Lock must be false after exception", SecretKeys.isLocked());
            assertEquals(Boolean.FALSE, getLockValue());

            return null;
        });
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testDoLocked_ReturnsSupplierValue() {
        String value = SecretKeys.doLocked(() -> "hello");
        assertEquals("hello", value);
    }

    @Test
    public void testDoUnlocked_ReturnsSupplierValue() {
        Integer value = SecretKeys.doUnlocked(() -> 42);
        assertEquals(Integer.valueOf(42), value);
    }
}
