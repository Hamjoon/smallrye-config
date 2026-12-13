package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * JUnit 4 test suite for {@link Expressions}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures</li>
 *   <li>Basic functional behaviour</li>
 *   <li>Edge‑cases such as nested calls and exception handling</li>
 *   <li>Thread‑local state cleanup</li>
 * </ul>
 */
public class ExpressionsTest {

    /* ------------------------------------------------------------
     *  1.  Public method signatures (extracted for documentation)
     * ------------------------------------------------------------ */
    // public static boolean isEnabled()
    // public static void withoutExpansion(final Runnable action)
    // public static <T> T withoutExpansion(Supplier<T> supplier)

    /* ------------------------------------------------------------
     *  2.  Basic functionality tests
     * ------------------------------------------------------------ */

    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // No prior interaction – thread‑local is null → should return true
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansion_RunnableExecutes() {
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable action = () -> executed.set(true);

        Expressions.withoutExpansion(action);
        assertTrue("Runnable action must be executed", executed.get());
    }

    @Test
    public void testWithoutExpansion_SupplierExecutesAndDisables() {
        AtomicBoolean executed = new AtomicBoolean(false);
        Supplier<String> supplier = () -> {
            executed.set(true);
            // Inside the supplier, expansion must be disabled
            assertFalse("Expansion must be disabled inside supplier", Expressions.isEnabled());
            return "result";
        };

        // Before call, expansion is enabled
        assertTrue(Expressions.isEnabled());

        String result = Expressions.withoutExpansion(supplier);
        assertEquals("result", result);
        assertTrue("Supplier must have been executed", executed.get());

        // After the call the thread‑local must be cleared → enabled again
        assertTrue("Expansion must be restored after withoutExpansion", Expressions.isEnabled());
    }

    /* ------------------------------------------------------------
     *  3.  Edge‑case and exception handling tests
     * ------------------------------------------------------------ */

    @Test
    public void testIsEnabledInsideNestedWithoutExpansion() {
        // Outer withoutExpansion disables expansion; inner call should see it disabled
        Supplier<Boolean> outer = () -> {
            assertFalse("Outer supplier should see expansion disabled", Expressions.isEnabled());

            // Nested call – should NOT re‑enable expansion
            Boolean innerResult = Expressions.withoutExpansion(() -> {
                assertFalse("Nested call must also see expansion disabled", Expressions.isEnabled());
                return Expressions.isEnabled(); // should be false
            });
            assertFalse("Nested call must return false (still disabled)", innerResult);
            return Expressions.isEnabled(); // still false inside outer
        };

        Boolean outerResult = Expressions.withoutExpansion(outer);
        assertFalse("Outer supplier should report expansion disabled", outerResult);

        // After everything, expansion must be back to enabled
        assertTrue("Expansion must be re‑enabled after nested calls", Expressions.isEnabled());
    }

    @Test
    public void testSupplierExceptionClearsThreadLocal() {
        RuntimeException thrown = new RuntimeException("boom");
        Supplier<Void> badSupplier = () -> {
            assertFalse("Expansion must be disabled before exception", Expressions.isEnabled());
            throw thrown;
        };

        try {
            Expressions.withoutExpansion(badSupplier);
            fail("Exception from supplier must propagate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", thrown, e);
        }

        // Thread‑local must be cleared even after exception → enabled again
        assertTrue("Expansion must be enabled after exception", Expressions.isEnabled());
    }

    @Test
    public void testRunnableExceptionClearsThreadLocal() {
        RuntimeException thrown = new RuntimeException("boom");
        Runnable badAction = () -> {
            assertFalse("Expansion must be disabled before exception", Expressions.isEnabled());
            throw thrown;
        };

        try {
            Expressions.withoutExpansion(badAction);
            fail("Exception from Runnable must propagate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", thrown, e);
        }

        // Verify cleanup
        assertTrue("Expansion must be enabled after Runnable exception", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // First call disables expansion
        Expressions.withoutExpansion(() -> {
            // Inside first call, expansion is disabled
            assertFalse(Expressions.isEnabled());

            // Second call should detect that expansion is already disabled
            AtomicBoolean innerExecuted = new AtomicBoolean(false);
            Expressions.withoutExpansion(() -> innerExecuted.set(true));

            assertTrue("Inner Runnable must have been executed", innerExecuted.get());

            // Still disabled after inner call
            assertFalse("Expansion must stay disabled after inner call", Expressions.isEnabled());
        });

        // After outer call finishes, expansion must be restored
        assertTrue("Expansion must be re‑enabled after outer call", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansion_SupplierReturnsNull() {
        // Ensure that a null return value is handled correctly
        Supplier<Object> nullSupplier = () -> null;
        Object result = Expressions.withoutExpansion(nullSupplier);
        assertNull("Supplier returning null should propagate null", result);
    }
}
