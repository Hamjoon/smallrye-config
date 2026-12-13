package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Normal behaviour of each public method.</li>
 *   <li>Thread‑local handling (default, disabled, nested calls).</li>
 *   <li>Exception propagation and clean‑up of the thread‑local flag.</li>
 * </ul>
 */
public class ExpressionsTest {

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures (extracted from Expressions)                */
    /* ---------------------------------------------------------------------- */
    // public static boolean isEnabled()
    // public static void withoutExpansion(Runnable action)
    // public static <T> T withoutExpansion(Supplier<T> supplier)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    /** isEnabled() should return {@code true} when no thread‑local value is set. */
    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // Ensure the thread‑local is cleared before the test
        Expressions.withoutExpansion(() -> {}); // this clears the ThreadLocal
        assertTrue("isEnabled() should be true by default", Expressions.isEnabled());
    }

    /** withoutExpansion(Runnable) must execute the runnable exactly once. */
    @Test
    public void testWithoutExpansionRunnableExecutes() {
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable action = () -> executed.set(true);

        Expressions.withoutExpansion(action);

        assertTrue("Runnable should have been executed", executed.get());
        // After execution the thread‑local must be cleared, so isEnabled() returns true again
        assertTrue("isEnabled() must be true after runnable execution", Expressions.isEnabled());
    }

    /** withoutExpansion(Supplier<T>) must return the supplier's result. */
    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        Supplier<String> supplier = () -> "expected";
        String result = Expressions.withoutExpansion(supplier);
        assertEquals("Supplier result must be returned unchanged", "expected", result);
        assertTrue("isEnabled() must be true after supplier execution", Expressions.isEnabled());
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case and thread‑local handling tests                              */
    /* ---------------------------------------------------------------------- */

    /** When a supplier is executed inside withoutExpansion, isEnabled() must be false. */
    @Test
    public void testIsEnabledDuringWithoutExpansionIsFalse() {
        Supplier<Boolean> supplier = Expressions::isEnabled;
        boolean inside = Expressions.withoutExpansion(supplier);
        assertFalse("isEnabled() must be false while inside withoutExpansion", inside);
        // After the call the flag must be cleared
        assertTrue("isEnabled() must be true after the call", Expressions.isEnabled());
    }

    /** Nested withoutExpansion calls must keep the flag disabled for the inner call. */
    @Test
    public void testNestedWithoutExpansionKeepsDisabled() {
        Supplier<Boolean> inner = Expressions::isEnabled;
        Supplier<Boolean> outer = () -> Expressions.withoutExpansion(inner);

        boolean result = Expressions.withoutExpansion(outer);
        assertFalse("Inner call should see isEnabled() == false", result);
        // Ensure the thread‑local is cleared after the outer call finishes
        assertTrue("isEnabled() must be true after nested calls", Expressions.isEnabled());
    }

    /** Supplier throwing an exception must propagate the exception and clean the flag. */
    @Test(expected = IllegalStateException.class)
    public void testWithoutExpansionSupplierExceptionPropagation() {
        Supplier<Void> throwingSupplier = () -> {
            throw new IllegalStateException("forced");
        };
        try {
            Expressions.withoutExpansion(throwingSupplier);
        } finally {
            // Even though the exception propagates, the ThreadLocal must be cleared
            assertTrue("ThreadLocal must be cleared after exception", Expressions.isEnabled());
        }
    }

    /** Runnable throwing an exception must propagate the exception and clean the flag. */
    @Test(expected = RuntimeException.class)
    public void testWithoutExpansionRunnableExceptionPropagation() {
        Runnable throwingRunnable = () -> {
            throw new RuntimeException("forced");
        };
        try {
            Expressions.withoutExpansion(throwingRunnable);
        } finally {
            // The flag must be cleared despite the exception
            assertTrue("ThreadLocal must be cleared after exception", Expressions.isEnabled());
        }
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity check – ensure the private constructor is unusable */
    /* ---------------------------------------------------------------------- */

    @Test(expected = UnsupportedOperationException.class)
    public void testPrivateConstructorThrows() throws Exception {
        // Use reflection to invoke the private constructor
        java.lang.reflect.Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
