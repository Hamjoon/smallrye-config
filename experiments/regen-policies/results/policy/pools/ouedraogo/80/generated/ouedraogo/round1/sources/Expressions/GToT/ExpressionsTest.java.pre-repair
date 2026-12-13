package io.smallrye.config;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import org.junit.Test;
import static org.junit.Assert.*;

public class ExpressionsTest {

    /* -----------------------------------------------------------------
     * 1. Basic behaviour of isEnabled()
     * ----------------------------------------------------------------- */
    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // No thread‑local value has been set yet.
        assertTrue("Expressions.isEnabled() should be true by default", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 2. Basic behaviour of withoutExpansion(Runnable)
     * ----------------------------------------------------------------- */
    @Test
    public void testWithoutExpansionRunnable_ExecutesAction() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable action = () -> ran.set(true);

        Expressions.withoutExpansion(action);

        assertTrue("Runnable passed to withoutExpansion should have been executed", ran.get());
        // After the call the flag must be cleared → isEnabled() returns true again.
        assertTrue("Expressions.isEnabled() must be true after withoutExpansion", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 3. Basic behaviour of withoutExpansion(Supplier)
     * ----------------------------------------------------------------- */
    @Test
    public void testWithoutExpansionSupplier_ReturnsValue() {
        Supplier<String> supplier = () -> "hello";

        String result = Expressions.withoutExpansion(supplier);

        assertEquals("Returned value must be supplied value", "hello", result);
        assertTrue("Expressions.isEnabled() must be true after withoutExpansion", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 4. Nested withoutExpansion calls – inner call sees expansion disabled
     * ----------------------------------------------------------------- */
    @Test
    public void testNestedWithoutExpansion_FlagBehaviour() {
        // Outer call disables expansion
        String outerResult = Expressions.withoutExpansion(() -> {
            // Inside the outer call, expansion is disabled (isEnabled() == false)
            assertFalse("Inside outer withoutExpansion, isEnabled() must be false", Expressions.isEnabled());

            // Inner call – should *not* modify the flag again
            String innerResult = Expressions.withoutExpansion(() -> {
                assertFalse("Inside nested withoutExpansion, isEnabled() must stay false", Expressions.isEnabled());
                return "inner";
            });

            assertEquals("inner", innerResult);
            // Still disabled while we are inside the outer block
            assertFalse("Still inside outer block, isEnabled() must remain false", Expressions.isEnabled());
            return "outer";
        });

        assertEquals("outer", outerResult);
        // After both calls the flag must be cleared → true
        assertTrue("After nested calls, isEnabled() must be true again", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 5. Supplier that throws – exception must propagate and flag cleaned
     * ----------------------------------------------------------------- */
    @Test
    public void testWithoutExpansionSupplier_ExceptionPropagation() {
        Supplier<Void> throwingSupplier = () -> {
            throw new IllegalStateException("boom");
        };

        try {
            Expressions.withoutExpansion(throwingSupplier);
            fail("Exception from supplier must propagate");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }

        // Flag must be cleaned even after exception
        assertTrue("After exception, isEnabled() must be true", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 6. Runnable that throws – exception must propagate and flag cleaned
     * ----------------------------------------------------------------- */
    @Test
    public void testWithoutExpansionRunnable_ExceptionPropagation() {
        Runnable throwingRunnable = () -> {
            throw new RuntimeException("run error");
        };

        try {
            Expressions.withoutExpansion(throwingRunnable);
            fail("Exception from Runnable must propagate");
        } catch (RuntimeException e) {
            assertEquals("run error", e.getMessage());
        }

        // Flag must be cleaned even after exception
        assertTrue("After exception, isEnabled() must be true", Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 7. Verify that withoutExpansion does *not* set the flag when already disabled
     * ----------------------------------------------------------------- */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled_DoesNotResetFlag() {
        // First call disables expansion
        Expressions.withoutExpansion(() -> {
            // Inside we call the overloaded version directly with a Supplier that checks the flag
            Integer count = Expressions.withoutExpansion(() -> {
                // The flag must still be false
                assertFalse("Flag must stay false when already disabled", Expressions.isEnabled());
                return 42;
            });
            assertEquals(Integer.valueOf(42), count);
        });
        // After the outer call the flag must be back to true
        assertTrue(Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 8. Multiple sequential calls – each call must start with a fresh flag
     * ----------------------------------------------------------------- */
    @Test
    public void testMultipleSequentialCalls_IndependentFlag() {
        // First call
        String first = Expressions.withoutExpansion(() -> "first");
        assertEquals("first", first);
        assertTrue(Expressions.isEnabled());

        // Second call
        String second = Expressions.withoutExpansion(() -> "second");
        assertEquals("second", second);
        assertTrue(Expressions.isEnabled());
    }

    /* -----------------------------------------------------------------
     * 9. Verify that the private constructor cannot be invoked (coverage)
     * ----------------------------------------------------------------- */
    @Test(expected = UnsupportedOperationException.class)
    public void testPrivateConstructorThrows() throws Exception {
        // Use reflection to access the private constructor
        java.lang.reflect.Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
        } catch (java.lang.reflect.InvocationTargetException e) {
            // The constructor itself throws UnsupportedOperationException,
            // which is wrapped by InvocationTargetException.
            throw (UnsupportedOperationException) e.getCause();
        }
    }
}
