package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive unit tests for {@link Expressions}.
 */
public class ExpressionsTest {

    /**
     * Verify that {@link Expressions#isEnabled()} returns {@code true}
     * when the thread‑local flag has never been set.
     */
    @Test
    public void testIsEnabledDefaultTrue() {
        // Ensure no previous state interferes
        Expressions.withoutExpansion(() -> true); // clears any leftover state
        assertTrue("Default state should be enabled", Expressions.isEnabled());
    }

    /**
     * Verify that {@link Expressions#isEnabled()} returns {@code false}
     * when the thread‑local flag is explicitly set to {@code false}.
     */
    @Test
    public void testIsEnabledWhenDisabled() {
        // Disable via withoutExpansion, then check flag inside the disabled block
        Expressions.withoutExpansion(() -> {
            assertFalse("Inside withoutExpansion the flag must be false", Expressions.isEnabled());
        });
        // After the block the flag should be back to default true
        assertTrue("After withoutExpansion the flag must be true again", Expressions.isEnabled());
    }

    /**
     * Ensure that the {@code Runnable} variant of {@code withoutExpansion}
     * executes the supplied action exactly once and restores the enabled state.
     */
    @Test
    public void testWithoutExpansionRunnableExecutesOnce() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> ran.set(true));
        assertTrue("Runnable should have been executed", ran.get());
        assertTrue("Enabled state must be restored after execution", Expressions.isEnabled());
    }

    /**
     * Verify that the {@code Supplier} variant returns the supplied value
     * and restores the enabled flag afterwards.
     */
    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        String expected = "result";
        String actual = Expressions.withoutExpansion(() -> expected);
        assertEquals("Supplier should return the expected value", expected, actual);
        assertTrue("Enabled state must be restored after supplier execution", Expressions.isEnabled());
    }

    /**
     * Test nested calls: the outer call disables expansion, the inner call
     * should see {@code isEnabled()} as {@code false} and must **not** modify the flag.
     */
    @Test
    public void testNestedWithoutExpansionCalls() {
        AtomicReference<Boolean> innerFlag = new AtomicReference<>(null);
        Expressions.withoutExpansion(() -> {
            // Inside outer disabled block
            assertFalse("Outer block must have disabled expansion", Expressions.isEnabled());

            // Nested call – should observe the same disabled state
            Expressions.withoutExpansion(() -> {
                innerFlag.set(Expressions.isEnabled());
                return null;
            });
            return null;
        });

        assertNotNull("Inner flag should have been set", innerFlag.get());
        assertFalse("Inner block must see expansion as disabled", innerFlag.get());
        // After both blocks, state must be back to enabled
        assertTrue("State must be restored to enabled after nested calls", Expressions.isEnabled());
    }

    /**
     * Ensure that when the supplied {@code Supplier} throws an exception,
     * the thread‑local flag is still cleared, restoring the default enabled state.
     */
    @Test
    public void testWithoutExpansionSupplierExceptionClearsFlag() {
        RuntimeException thrown = new RuntimeException("intentional");
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the disabled block we deliberately throw
                throw thrown;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by the supplier", thrown, e);
        }
        // After the exception the flag must be cleared (i.e., enabled again)
        assertTrue("Enabled state must be restored after exception", Expressions.isEnabled());
    }

    /**
     * Verify that calling {@code withoutExpansion} when the flag is already disabled
     * does not change the flag and simply executes the action.
     */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        AtomicBoolean ran = new AtomicBoolean(false);
        // First, disable the flag manually using the public API
        Expressions.withoutExpansion(() -> {
            // Inside disabled block, call withoutExpansion again
            Expressions.withoutExpansion(() -> ran.set(true));
            // At this point, the flag should still be false
            assertFalse("Flag should remain false inside already disabled block", Expressions.isEnabled());
        });
        assertTrue("Runnable inside already disabled block should have executed", ran.get());
        // After exiting the outer block, flag must be true again
        assertTrue("Flag must be restored to true after outer block", Expressions.isEnabled());
    }

    /**
     * Confirm that the constructor of {@link Expressions} is unreachable (throws).
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testConstructorThrows() throws Exception {
        // Use reflection to invoke the private constructor
        java.lang.reflect.Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }
}
