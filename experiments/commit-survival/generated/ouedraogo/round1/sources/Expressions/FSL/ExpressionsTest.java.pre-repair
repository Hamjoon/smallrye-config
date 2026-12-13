package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

public class ExpressionsTest {

    @Test
    public void testDefaultIsEnabled() {
        // By default the thread‑local flag is not set, so isEnabled() must return true
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableDisablesExpansion() {
        final AtomicBoolean insideFlag = new AtomicBoolean(true);
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the expansion must be disabled
            insideFlag.set(Expressions.isEnabled());
        });
        // The runnable should have seen the flag as false
        assertFalse("Inside runnable, expansion should be disabled", insideFlag.get());
        // After the call the flag must be restored to its default (enabled)
        assertTrue("After withoutExpansion, expansion should be re‑enabled", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplierReturnsValueAndDisables() {
        final AtomicBoolean insideFlag = new AtomicBoolean(true);
        String result = Expressions.withoutExpansion(() -> {
            // Supplier should see expansion disabled
            insideFlag.set(Expressions.isEnabled());
            return "expected";
        });
        assertEquals("expected", result);
        assertFalse("Supplier should have seen expansion disabled", insideFlag.get());
        // After the call the thread‑local must be cleared, returning to enabled state
        assertTrue("After withoutExpansion, expansion should be re‑enabled", Expressions.isEnabled());
    }

    @Test
    public void testNestedWithoutExpansionSuppliers() {
        final AtomicReference<Boolean> outerFlag = new AtomicReference<>(null);
        final AtomicReference<Boolean> innerFlag = new AtomicReference<>(null);

        String outerResult = Expressions.withoutExpansion(() -> {
            // Outer sees disabled
            outerFlag.set(Expressions.isEnabled());

            String innerResult = Expressions.withoutExpansion(() -> {
                // Inner is called while the thread‑local is already disabled
                innerFlag.set(Expressions.isEnabled());
                return "inner";
            });
            assertEquals("inner", innerResult);
            return "outer";
        });

        assertEquals("outer", outerResult);
        assertFalse("Outer supplier should see expansion disabled", outerFlag.get());
        assertFalse("Inner supplier should also see expansion disabled", innerFlag.get());
        // After the outer call finishes the flag must be restored to the default (enabled)
        assertTrue("After nested withoutExpansion, expansion should be re‑enabled", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // First call disables expansion for the current thread
        Expressions.withoutExpansion(() -> {
            assertFalse("First level should have disabled expansion", Expressions.isEnabled());

            // Inside the disabled context we call withoutExpansion again.
            // Because expansion is already disabled, the method must *not* modify the ThreadLocal.
            String inner = Expressions.withoutExpansion(() -> {
                assertFalse("Second level must still see expansion disabled", Expressions.isEnabled());
                return "innerResult";
            });
            assertEquals("innerResult", inner);

            // Still disabled at this point
            assertFalse("After inner call, expansion must remain disabled", Expressions.isEnabled());
        });

        // After the outer call the thread‑local is cleared, so we are back to enabled
        assertTrue("After outer withoutExpansion, expansion should be re‑enabled", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableExceptionPropagationAndReset() {
        final RuntimeException ex = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the runnable the flag must be disabled
                assertFalse(Expressions.isEnabled());
                throw ex;
            });
            fail("Exception should have propagated out of withoutExpansion");
        } catch (RuntimeException caught) {
            assertSame("Caught exception must be the one thrown inside runnable", ex, caught);
        }
        // Even after an exception, the thread‑local must be cleared
        assertTrue("After exception, expansion should be re‑enabled", Expressions.isEnabled());
    }
}
