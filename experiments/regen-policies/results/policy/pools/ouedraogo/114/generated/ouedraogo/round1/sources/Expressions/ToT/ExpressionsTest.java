package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class ExpressionsTest {

    /* ----------------------------------------------------------------------
     *  Constructor
     * ---------------------------------------------------------------------- */
    @Test
    public void constructorThrowsUnsupportedOperationException() throws Exception {
        Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Expected UnsupportedOperationException");
        } catch (InvocationTargetException ite) {
            assertThat(ite.getCause(), instanceOf(UnsupportedOperationException.class));
        }
    }

    /* ----------------------------------------------------------------------
     *  isEnabled()
     * ---------------------------------------------------------------------- */
    @Test
    public void isEnabledDefaultsToTrue() {
        // No thread‑local value has been set yet
        assertTrue("isEnabled should be true when no value is stored", Expressions.isEnabled());
    }

    /* ----------------------------------------------------------------------
     *  withoutExpansion(Runnable)
     * ---------------------------------------------------------------------- */
    @Test
    public void withoutExpansionRunnableDisablesExpansionDuringAction() {
        // Before the call expansion is enabled
        assertTrue(Expressions.isEnabled());

        final AtomicBoolean insideWasDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            // Inside the runnable expansion must be disabled
            insideWasDisabled.set(!Expressions.isEnabled());
        });

        // After the call expansion must be restored to enabled
        assertTrue("Expansion should be re‑enabled after runnable completes", Expressions.isEnabled());
        assertTrue("Inside runnable should have seen expansion disabled", insideWasDisabled.get());
    }

    @Test
    public void withoutExpansionRunnablePropagatesExceptionAndRestoresState() {
        assertTrue(Expressions.isEnabled());

        RuntimeException thrown = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion must be disabled inside runnable", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception expected");
        } catch (RuntimeException e) {
            assertSame("Same exception should be propagated", thrown, e);
        }

        // State must be restored even after an exception
        assertTrue("Expansion must be re‑enabled after exception", Expressions.isEnabled());
    }

    /* ----------------------------------------------------------------------
     *  withoutExpansion(Supplier<T>)
     * ---------------------------------------------------------------------- */
    @Test
    public void withoutExpansionSupplierReturnsValueAndDisablesDuringCall() {
        assertTrue(Expressions.isEnabled());

        String result = Expressions.withoutExpansion(() -> {
            assertFalse("Expansion must be disabled inside supplier", Expressions.isEnabled());
            return "value";
        });

        assertEquals("value", result);
        assertTrue("Expansion must be re‑enabled after supplier returns", Expressions.isEnabled());
    }

    @Test
    public void withoutExpansionSupplierPropagatesExceptionAndCleansThreadLocal() {
        assertTrue(Expressions.isEnabled());

        RuntimeException thrown = new IllegalStateException("failure");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse(Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception expected");
        } catch (RuntimeException e) {
            assertSame(thrown, e);
        }

        // ThreadLocal must be cleared after the exception
        assertTrue("Expansion must be true after exception", Expressions.isEnabled());
    }

    /* ----------------------------------------------------------------------
     *  Nested calls
     * ---------------------------------------------------------------------- */
    @Test
    public void nestedWithoutExpansionCallsMaintainDisabledState() {
        assertTrue(Expressions.isEnabled());

        final AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);
        final AtomicBoolean outerSeenDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            outerSeenDisabled.set(!Expressions.isEnabled()); // should be true
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled.set(!Expressions.isEnabled()); // should also be true
            });
        });

        assertTrue("Outer call should have seen expansion disabled", outerSeenDisabled.get());
        assertTrue("Inner call should have seen expansion disabled", innerSeenDisabled.get());
        assertTrue("Expansion must be re‑enabled after nested calls", Expressions.isEnabled());
    }

    @Test
    public void withoutExpansionWhenAlreadyDisabledExecutesWithoutChangingThreadLocal() {
        // First call disables expansion
        Expressions.withoutExpansion(() -> {
            // Inside this block expansion is already disabled
            assertFalse(Expressions.isEnabled());

            // Call withoutExpansion again – it should NOT touch the ThreadLocal because isEnabled() is false
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion must stay disabled in nested call", Expressions.isEnabled());
            });
        });

        // After returning, expansion must be enabled again
        assertTrue(Expressions.isEnabled());
    }
}
