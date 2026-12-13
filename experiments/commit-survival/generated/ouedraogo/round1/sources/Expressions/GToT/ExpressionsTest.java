package io.smallrye.config;

import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ExpressionsTest {

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // When the thread‑local has never been set, isEnabled() must return true
        assertTrue("Default state should be enabled", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableExecutesAction() {
        AtomicBoolean executed = new AtomicBoolean(false);
        Runnable action = () -> executed.set(true);

        Expressions.withoutExpansion(action);
        assertTrue("Runnable action should have been executed", executed.get());
    }

    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        Supplier<String> supplier = () -> "expected";
        String result = Expressions.withoutExpansion(supplier);
        assertEquals("Supplier value should be returned unchanged", "expected", result);
    }

    /* -------------------------------------------------
     *  Edge‑case / state restoration tests
     * ------------------------------------------------- */

    @Test
    public void testIsEnabled_TemporaryDisableDuringWithoutExpansion() {
        // Outside the call the flag must be true
        assertTrue(Expressions.isEnabled());

        Supplier<Boolean> supplier = () -> {
            // Inside the supplier the flag must be false
            assertFalse("Flag must be disabled inside withoutExpansion", Expressions.isEnabled());
            return Expressions.isEnabled(); // should be false
        };

        Boolean insideFlag = Expressions.withoutExpansion(supplier);
        assertFalse("Supplier observed flag as false", insideFlag);

        // After the call the flag must be restored to true
        assertTrue("Flag must be restored to true after withoutExpansion", Expressions.isEnabled());
    }

    @Test
    public void testNestedWithoutExpansionCalls_DoNotInterfere() {
        // Outer withoutExpansion disables the flag
        String outerResult = Expressions.withoutExpansion(() -> {
            assertFalse("Flag must be false inside outer supplier", Expressions.isEnabled());

            // Inner call while flag is already false
            String innerResult = Expressions.withoutExpansion(() -> {
                // The flag should still be false
                assertFalse("Flag must remain false inside nested supplier", Expressions.isEnabled());
                return "inner";
            });

            assertEquals("inner", innerResult);
            return "outer";
        });

        assertEquals("outer", outerResult);
        // After both calls the flag must be back to the default (true)
        assertTrue("Flag must be restored to true after nested calls", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplierThrowsException_ThreadLocalRestored() {
        Supplier<Void> throwingSupplier = () -> {
            // Inside the supplier the flag is disabled
            assertFalse("Flag must be false inside throwing supplier", Expressions.isEnabled());
            throw new IllegalStateException("Intentional failure");
        };

        try {
            Expressions.withoutExpansion(throwingSupplier);
            fail("Exception from supplier should have propagated");
        } catch (IllegalStateException e) {
            assertEquals("Intentional failure", e.getMessage());
        }

        // After the exception the thread‑local must be cleared → default true
        assertTrue("Flag must be restored to true after exception", Expressions.isEnabled());
    }

    /* -------------------------------------------------
     *  Additional sanity checks
     * ------------------------------------------------- */

    @Test
    public void testWithoutExpansionWhenAlreadyDisabled_DoesNotRe‑setThreadLocal() {
        // First call disables the flag for the duration of its supplier
        Expressions.withoutExpansion(() -> {
            // Inside, the flag is false
            assertFalse(Expressions.isEnabled());

            // Call again while flag is already false
            String inner = Expressions.withoutExpansion(() -> {
                // The flag must still be false and must not be altered
                assertFalse(Expressions.isEnabled());
                return "inner";
            });

            assertEquals("inner", inner);
            return null;
        });

        // After the outer call the flag must be back to true
        assertTrue(Expressions.isEnabled());
    }
}
