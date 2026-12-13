package io.smallrye.config;

import org.junit.After;
import org.junit.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class ExpressionsTest {

    /*** 1. List of public methods ***/
    // public static boolean isEnabled()
    // public static void withoutExpansion(Runnable action)
    // public static <T> T withoutExpansion(Supplier<T> supplier)

    /*** Helper to ensure thread‑local state is clean after each test ***/
    @After
    public void cleanUp() {
        // any lingering ENABLE flag is removed by invoking withoutExpansion with a no‑op.
        // This also guarantees that isEnabled() returns true for the next test.
        Expressions.withoutExpansion(() -> {});
    }

    /*** Basic test for isEnabled() – default should be true ***/
    @Test
    public void testIsEnabled_DefaultIsTrue() {
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    /*** Basic test for withoutExpansion(Runnable) – action is executed ***/
    @Test
    public void testWithoutExpansionRunnable_ActionExecuted() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Runnable action = () -> ran.set(true);

        Expressions.withoutExpansion(action);
        assertTrue("Runnable action should have been executed", ran.get());
    }

    /*** Verify that inside a withoutExpansion block the flag is false ***/
    @Test
    public void testWithoutExpansionRunnable_FlagIsFalseInside() {
        AtomicBoolean flagSeenInside = new AtomicBoolean(true);
        Runnable action = () -> flagSeenInside.set(Expressions.isEnabled());

        Expressions.withoutExpansion(action);
        assertFalse("isEnabled() should be false inside withoutExpansion block", flagSeenInside.get());
    }

    /*** Basic test for withoutExpansion(Supplier) – value is returned ***/
    @Test
    public void testWithoutExpansionSupplier_ReturnsValue() {
        Supplier<String> supplier = () -> "expected";
        String result = Expressions.withoutExpansion(supplier);
        assertEquals("Supplier should return the expected value", "expected", result);
    }

    /*** Verify that inside a withoutExpansion block the flag is false (Supplier version) ***/
    @Test
    public void testWithoutExpansionSupplier_FlagIsFalseInside() {
        Supplier<Boolean> supplier = Expressions::isEnabled;
        Boolean inside = Expressions.withoutExpansion(supplier);
        assertFalse("isEnabled() should be false inside withoutExpansion block", inside);
    }

    /*** Edge case: nested withoutExpansion calls – inner sees flag still false ***/
    @Test
    public void testNestedWithoutExpansion_FlagRemainsFalse() {
        AtomicBoolean innerSeenEnabled = new AtomicBoolean(true);

        Expressions.withoutExpansion(() -> {
            // outer disables expansion
            Expressions.withoutExpansion(() -> {
                // inner should NOT re‑enable; it should see the flag as false
                innerSeenEnabled.set(Expressions.isEnabled());
                return null;
            });
            return null;
        });

        assertFalse("Inner withoutExpansion should see isEnabled() == false", innerSeenEnabled.get());
    }

    /*** Edge case: supplier throws a runtime exception – exception propagates and flag is cleared ***/
    @Test
    public void testWithoutExpansionSupplier_ExceptionPropagation() {
        RuntimeException expected = new RuntimeException("boom");
        Supplier<Object> throwingSupplier = () -> {
            // At this point the flag must be false
            assertFalse("Flag must be false before exception", Expressions.isEnabled());
            throw expected;
        };

        try {
            Expressions.withoutExpansion(throwingSupplier);
            fail("Exception should have propagated out of withoutExpansion");
        } catch (RuntimeException e) {
            assertSame("Propagated exception should be the original one", expected, e);
        }

        // After the exception the thread‑local must have been cleared, so isEnabled() returns true again
        assertTrue("Flag must be restored to true after exception", Expressions.isEnabled());
    }

    /*** Edge case: passing null Runnable – should throw NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionRunnable_NullArgument() {
        Expressions.withoutExpansion((Runnable) null);
    }

    /*** Edge case: passing null Supplier – should throw NullPointerException ***/
    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionSupplier_NullArgument() {
        Expressions.withoutExpansion((Supplier<?>) null);
    }
}
