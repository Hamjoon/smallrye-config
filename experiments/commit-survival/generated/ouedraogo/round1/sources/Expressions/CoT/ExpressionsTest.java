package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import java.lang.reflect.Constructor;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ExpressionsTest {

    /* ----------------------------------------------------------------------
     * List of public methods (extracted from Expressions)
     * ----------------------------------------------------------------------
     * public static boolean isEnabled()
     * public static void withoutExpansion(Runnable action)
     * public static <T> T withoutExpansion(Supplier<T> supplier)
     * ---------------------------------------------------------------------- */

    /** Test that the default state is enabled (true). */
    @Test
    public void testIsEnabledDefault() {
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    /** Test that a Runnable executed via withoutExpansion sees the flag disabled. */
    @Test
    public void testWithoutExpansionRunnableDisables() {
        final boolean[] disabledSeen = {false};

        Expressions.withoutExpansion(() -> {
            // Inside the block the flag must be false
            disabledSeen[0] = !Expressions.isEnabled();
        });

        assertTrue("Inside withoutExpansion Runnable, isEnabled() should be false", disabledSeen[0]);
        // After execution the flag must be restored to true
        assertTrue("After withoutExpansion Runnable, isEnabled() should be true again", Expressions.isEnabled());
    }

    /** Test that a Supplier executed via withoutExpansion returns its value and sees the flag disabled. */
    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        Supplier<Integer> supplier = () -> {
            assertFalse("Inside withoutExpansion Supplier, isEnabled() should be false", Expressions.isEnabled());
            return 42;
        };

        int result = Expressions.withoutExpansion(supplier);
        assertEquals("Supplier should return the expected value", 42, result);
        // After execution the flag must be restored to true
        assertTrue("After withoutExpansion Supplier, isEnabled() should be true again", Expressions.isEnabled());
    }

    /** Test nested calls to withoutExpansion – inner call should see the flag already disabled. */
    @Test
    public void testNestedWithoutExpansion() {
        Expressions.withoutExpansion(() -> {
            // Outer block: disabled
            assertFalse("Outer block: isEnabled() should be false", Expressions.isEnabled());

            Expressions.withoutExpansion(() -> {
                // Inner block: still disabled
                assertFalse("Inner block: isEnabled() should still be false", Expressions.isEnabled());
            });

            // After inner block, still inside outer block: disabled
            assertFalse("After inner block, still inside outer block: isEnabled() should be false", Expressions.isEnabled());
        });

        // After outer block, flag must be restored
        assertTrue("After nested withoutExpansion, isEnabled() should be true again", Expressions.isEnabled());
    }

    /** Verify that calling withoutExpansion with a null Runnable throws NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionRunnableNull() {
        Expressions.withoutExpansion((Runnable) null);
    }

    /** Verify that calling withoutExpansion with a null Supplier throws NullPointerException. */
    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionSupplierNull() {
        Expressions.withoutExpansion((Supplier<?>) null);
    }

    /** The private constructor should throw UnsupportedOperationException when invoked via reflection. */
    @Test(expected = UnsupportedOperationException.class)
    public void testPrivateConstructorThrows() throws Exception {
        Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }

    /** Ensure that the thread‑local flag is cleaned up even when the supplier throws an exception. */
    @Test
    public void testWithoutExpansionSupplierExceptionCleansThreadLocal() {
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the block the flag must be false
                assertFalse("Inside supplier before exception, isEnabled() should be false", Expressions.isEnabled());
                throw new IllegalStateException("forced");
            });
            fail("Exception from supplier should propagate");
        } catch (IllegalStateException e) {
            assertEquals("forced", e.getMessage());
        }

        // After the exception the flag must be restored to true
        assertTrue("After exception, isEnabled() should be true again", Expressions.isEnabled());
    }

    /** Verify that calling withoutExpansion when the flag is already disabled simply executes the supplier. */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // First call disables the flag
        Expressions.withoutExpansion(() -> {
            assertFalse("First level disabled", Expressions.isEnabled());

            // Second call should go through the else branch (flag already false)
            String inner = Expressions.withoutExpansion(() -> {
                assertFalse("Second level should still see disabled flag", Expressions.isEnabled());
                return "inner";
            });
            assertEquals("inner", inner);
        });

        // After all calls the flag must be true again
        assertTrue("After all calls, flag should be true", Expressions.isEnabled());
    }
}
