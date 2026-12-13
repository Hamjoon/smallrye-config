package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link Expressions}.
 */
public class ExpressionsTest {

    /**
     * The private constructor must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testConstructorThrows() throws Exception {
        // Use reflection to invoke the private constructor.
        java.lang.reflect.Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
        } finally {
            // The expected exception is thrown by the constructor itself,
            // not by reflection machinery.
        }
    }

    /**
     * By default, {@code isEnabled()} should return {@code true}
     * when the thread‑local flag has never been set.
     */
    @Test
    public void testIsEnabledDefault() {
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    /**
     * {@code withoutExpansion(Supplier)} must temporarily disable expansion.
     * Inside the supplied lambda {@code isEnabled()} must be {@code false},
     * and after the call it must be restored to {@code true}.
     */
    @Test
    public void testWithoutExpansionDisablesExpansion() {
        final AtomicBoolean insideWasDisabled = new AtomicBoolean(false);

        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be false
            insideWasDisabled.set(!Expressions.isEnabled());
            return "value";
        });

        assertEquals("value", result);
        assertTrue("Expansion should be disabled inside the supplier", insideWasDisabled.get());
        assertTrue("Expansion must be re‑enabled after withoutExpansion returns", Expressions.isEnabled());
    }

    /**
     * Verify that a {@code Runnable} variant behaves the same as the {@code Supplier} variant.
     */
    @Test
    public void testWithoutExpansionRunnable() {
        final AtomicBoolean insideWasDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            insideWasDisabled.set(!Expressions.isEnabled());
        });

        assertTrue("Expansion should be disabled inside the runnable", insideWasDisabled.get());
        assertTrue("Expansion must be re‑enabled after withoutExpansion returns", Expressions.isEnabled());
    }

    /**
     * Nested calls to {@code withoutExpansion} must keep expansion disabled
     * for the whole nested period and restore it only after the outermost call.
     */
    @Test
    public void testNestedWithoutExpansion() {
        final AtomicBoolean outerSeenDisabled = new AtomicBoolean(false);
        final AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            outerSeenDisabled.set(!Expressions.isEnabled()); // should be true (disabled)

            // Nested call – since expansion is already disabled, the inner call
            // should take the “else” branch and simply execute the supplier.
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled.set(!Expressions.isEnabled()); // still disabled
                return null;
            });

            return null;
        });

        assertTrue("Outer call should see expansion disabled", outerSeenDisabled.get());
        assertTrue("Inner call should also see expansion disabled", innerSeenDisabled.get());
        assertTrue("After nested calls expansion must be re‑enabled", Expressions.isEnabled());
    }

    /**
     * If the supplied {@code Supplier} throws an exception, the thread‑local flag must be cleared,
     * leaving {@code isEnabled()} true for subsequent operations.
     */
    @Test
    public void testExceptionDoesNotLeakThreadLocal() {
        final RuntimeException expected = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the supplier expansion is disabled
                assertFalse("Expansion must be disabled inside supplier", Expressions.isEnabled());
                throw expected;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by the supplier", expected, e);
        }
        // After the exception the flag must be cleared
        assertTrue("Expansion must be re‑enabled after exception", Expressions.isEnabled());
    }

    /**
     * When expansion is already disabled (because we are already inside a
     * {@code withoutExpansion} block), the method should simply execute the
     * supplied action without altering the thread‑local state.
     */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        final AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);
        final AtomicBoolean outerSeenDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            outerSeenDisabled.set(!Expressions.isEnabled()); // should be true (disabled)

            // Inside the outer block, expansion is already disabled.
            // The inner call should go to the else‑branch.
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled.set(!Expressions.isEnabled()); // still disabled
                return null;
            });

            return null;
        });

        assertTrue("Outer block should see expansion disabled", outerSeenDisabled.get());
        assertTrue("Inner block should also see expansion disabled", innerSeenDisabled.get());
        assertTrue("After the outer block expansion must be re‑enabled", Expressions.isEnabled());
    }
}
