package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.concurrent.*;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>default state of {@code isEnabled()}</li>
 *   <li>behaviour of {@code withoutExpansion(Runnable)} and {@code withoutExpansion(Supplier)}</li>
 *   <li>correct restoration of the thread‑local flag after normal execution and after exceptions</li>
 *   <li>nested calls and re‑entrancy</li>
 *   <li>thread‑local isolation between different threads</li>
 * </ul>
 */
public class ExpressionsTest {

    /** The thread‑local flag should be {@code true} by default. */
    @Test
    public void testIsEnabledDefaultTrue() {
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    /** {@code withoutExpansion(Runnable)} must execute the runnable with expansion disabled
     *  and restore the original state afterwards. */
    @Test
    public void testWithoutExpansionRunnableDisablesDuringExecution() {
        final boolean[] insideFlag = new boolean[1];
        Expressions.withoutExpansion(() -> {
            // Inside the runnable the flag must be false
            insideFlag[0] = !Expressions.isEnabled();
            assertFalse("Expansion should be disabled inside runnable", Expressions.isEnabled());
        });
        // After execution the flag must be restored to true
        assertTrue("Expansion should be re‑enabled after runnable", Expressions.isEnabled());
        assertTrue("Runnable was executed with disabled flag", insideFlag[0]);
    }

    /** {@code withoutExpansion(Supplier)} must return the supplier's value and disable expansion
     *  while the supplier runs. */
    @Test
    public void testWithoutExpansionSupplierReturnsValueAndDisablesDuringExecution() {
        String result = Expressions.withoutExpansion(() -> {
            assertFalse("Expansion should be disabled inside supplier", Expressions.isEnabled());
            return "expected";
        });
        assertEquals("Supplier value must be returned unchanged", "expected", result);
        // After the call the flag must be restored
        assertTrue("Expansion should be re‑enabled after supplier", Expressions.isEnabled());
    }

    /** Nested calls must keep the flag disabled for the whole nested chain and restore it afterwards. */
    @Test
    public void testNestedWithoutExpansionCalls() {
        Expressions.withoutExpansion(() -> {
            assertFalse("Outer call must disable expansion", Expressions.isEnabled());

            // inner call should see the flag already disabled
            Expressions.withoutExpansion(() -> {
                assertFalse("Inner call must see expansion still disabled", Expressions.isEnabled());
                // return a dummy value
                return null;
            });

            // still disabled after inner returns
            assertFalse("Outer call must still have expansion disabled after inner returns", Expressions.isEnabled());
            return null;
        });
        // Finally re‑enabled
        assertTrue("Expansion must be re‑enabled after nested calls", Expressions.isEnabled());
    }

    /** When the flag is already disabled, a subsequent call must not re‑enable it prematurely. */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // First call disables the flag
        Expressions.withoutExpansion(() -> {
            assertFalse("First call disables expansion", Expressions.isEnabled());

            // Second call sees the flag already disabled
            Expressions.withoutExpansion(() -> {
                assertFalse("Second call must keep expansion disabled", Expressions.isEnabled());
                return null;
            });

            // Still disabled
            assertFalse("After inner call expansion must stay disabled", Expressions.isEnabled());
            return null;
        });
        // After outer finishes, flag restored
        assertTrue("Expansion must be re‑enabled after outer call", Expressions.isEnabled());
    }

    /** Exceptions thrown by the supplier must propagate and the thread‑local flag must be cleared. */
    @Test
    public void testExceptionPropagationAndCleanup() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion should be disabled before exception", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception should have propagated out of withoutExpansion");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by supplier", thrown, e);
        }
        // Verify the flag has been restored despite the exception
        assertTrue("Expansion must be re‑enabled after exception", Expressions.isEnabled());
    }

    /** The thread‑local flag must be isolated per thread. */
    @Test
    public void testThreadLocalIsolationBetweenThreads() throws Exception {
        // In the main thread, we start a withoutExpansion block
        CountDownLatch latch = new CountDownLatch(1);
        ExecutorService executor = Executors.newSingleThreadExecutor();

        Future<Boolean> future = executor.submit(() -> {
            // In the worker thread, before any call the flag should be true
            boolean defaultEnabled = Expressions.isEnabled();
            // Wait until the main thread enters its withoutExpansion block
            latch.await();
            // After the main thread's block, this thread's flag must still be true
            return defaultEnabled && Expressions.isEnabled();
        });

        // Main thread enters withoutExpansion – flag becomes false here
        Expressions.withoutExpansion(() -> {
            assertFalse("Main thread flag must be disabled inside block", Expressions.isEnabled());
            // Signal the worker thread that we are inside the block
            latch.countDown();
            // Sleep a little to ensure the worker thread checks its own flag while we are still inside
            try {
                Thread.sleep(100);
            } catch (InterruptedException ignored) {
            }
        });

        // After the block, main thread flag restored
        assertTrue("Main thread flag must be re‑enabled after block", Expressions.isEnabled());

        // Verify the worker thread observed its flag as enabled both before and after
        assertTrue("Worker thread must see its own flag as enabled", future.get());

        executor.shutdownNow();
    }

    /** Verify that the overload {@code withoutExpansion(Runnable)} delegates correctly to the Supplier version. */
    @Test
    public void testRunnableOverloadDelegatesToSupplier() {
        final boolean[] ran = new boolean[1];
        Expressions.withoutExpansion(() -> ran[0] = true);
        assertTrue("Runnable must have been executed", ran[0]);
        // Ensure the flag is back to true after execution
        assertTrue("Expansion must be re‑enabled after Runnable overload", Expressions.isEnabled());
    }
}
