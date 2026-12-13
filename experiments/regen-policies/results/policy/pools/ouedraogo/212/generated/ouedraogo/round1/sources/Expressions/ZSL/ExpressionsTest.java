package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ExpressionsTest {

    @Test
    public void testDefaultIsEnabled() {
        // By default, ThreadLocal is null, so isEnabled should be true
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableDisablesDuringExecution() {
        final boolean[] insideSeenDisabled = new boolean[1];
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the flag must be disabled
            insideSeenDisabled[0] = !Expressions.isEnabled();
        });
        // The runnable observed the disabled state
        assertTrue(insideSeenDisabled[0]);

        // After execution the flag must be restored to enabled
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplierReturnsValueAndDisablesDuringExecution() {
        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be disabled
            assertFalse(Expressions.isEnabled());
            return "computed";
        });
        assertEquals("computed", result);
        // After the call the flag must be restored
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testNestedWithoutExpansionKeepsDisabledInsideInner() {
        final boolean[] outerSeenDisabled = new boolean[1];
        final boolean[] innerSeenDisabled = new boolean[1];

        Expressions.withoutExpansion(() -> {
            // Outer block sees disabled
            outerSeenDisabled[0] = !Expressions.isEnabled();

            // Inner call should see the same disabled state
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled[0] = !Expressions.isEnabled();
            });
        });

        // Both outer and inner observed the disabled state
        assertTrue(outerSeenDisabled[0]);
        assertTrue(innerSeenDisabled[0]);

        // After both calls the flag must be enabled again
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionWhenAlreadyDisabledDoesNotResetFlagPrematurely() {
        // Enter a disabled context
        Expressions.withoutExpansion(() -> {
            // Inside the first disabled context, call withoutExpansion again
            Expressions.withoutExpansion(() -> {
                // Still disabled
                assertFalse(Expressions.isEnabled());
            });
            // Still disabled after the inner call
            assertFalse(Expressions.isEnabled());
        });
        // After exiting the outer context the flag must be enabled again
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testMultipleSequentialCallsRestoreStateEachTime() {
        // First call (Runnable)
        Expressions.withoutExpansion(() -> {
            assertFalse(Expressions.isEnabled());
        });
        assertTrue(Expressions.isEnabled());

        // Second call (Supplier)
        String value = Expressions.withoutExpansion(() -> {
            assertFalse(Expressions.isEnabled());
            return "ok";
        });
        assertEquals("ok", value);
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableDoesNotThrowWhenSupplierReturnsNull() {
        // The Runnable version internally uses a Supplier that returns null.
        // Verify that no exception is thrown and the flag is handled correctly.
        Expressions.withoutExpansion(() -> {
            assertFalse(Expressions.isEnabled());
        });
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testIsEnabledThreadLocalIsolation() throws Exception {
        // Run a task in a separate thread that disables expansion,
        // and ensure the main thread's state is unaffected.
        Thread t = new Thread(() -> {
            Expressions.withoutExpansion(() -> {
                assertFalse(Expressions.isEnabled());
            });
            // After the block the thread's flag should be enabled again
            assertTrue(Expressions.isEnabled());
        });
        t.start();
        t.join();

        // Main thread must still be enabled
        assertTrue(Expressions.isEnabled());
    }
}
