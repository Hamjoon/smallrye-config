package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive tests for {@link Expressions}.
 */
public class ExpressionsTest {

    /**
     * By default the thread‑local flag is not set, therefore {@link Expressions#isEnabled()}
     * must return {@code true}.
     */
    @Test
    public void testIsEnabledDefault() {
        // Ensure no previous test left a value in the ThreadLocal
        Expressions.isEnabled(); // just to trigger any lazy init
        assertTrue("Expressions should be enabled by default", Expressions.isEnabled());
    }

    /**
     * Verify that {@link Expressions#withoutExpansion(Runnable)} disables expansion
     * for the duration of the runnable and restores the original state afterwards.
     */
    @Test
    public void testWithoutExpansionRunnable() {
        // Flag that will be set inside the runnable to capture the value seen from inside
        final AtomicBoolean insideFlag = new AtomicBoolean(true);

        Expressions.withoutExpansion(() -> {
            // Inside the runnable expansion must be disabled
            insideFlag.set(Expressions.isEnabled());
        });

        // Inside the runnable we expected false
        assertFalse("Expansion should be disabled inside withoutExpansion(Runnable)", insideFlag.get());

        // After the call the flag must be restored to the default (true)
        assertTrue("Expansion should be re‑enabled after withoutExpansion(Runnable)", Expressions.isEnabled());
    }

    /**
     * Verify that {@link Expressions#withoutExpansion(Supplier)} returns the supplied value
     * and correctly toggles the thread‑local flag.
     */
    @Test
    public void testWithoutExpansionSupplier() {
        final String expected = "result";

        String actual = Expressions.withoutExpansion(() -> {
            // Inside the supplier expansion must be disabled
            assertFalse("Expansion should be disabled inside withoutExpansion(Supplier)", Expressions.isEnabled());
            return expected;
        });

        assertEquals("Supplier should return the expected value", expected, actual);

        // After execution the flag must be restored
        assertTrue("Expansion should be re‑enabled after withoutExpansion(Supplier)", Expressions.isEnabled());
    }

    /**
     * Nested calls: the inner call should see expansion already disabled and must **not**
     * reset the flag to the original state prematurely.
     */
    @Test
    public void testNestedWithoutExpansion() {
        final AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);
        final AtomicBoolean outerSeenEnabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            // Outer sees disabled
            outerSeenEnabled.set(Expressions.isEnabled());

            // Inner call – flag already false, so it should just run the supplier
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled.set(Expressions.isEnabled()); // should be false
                return null;
            });
        });

        assertFalse("Outer call should see expansion disabled", outerSeenEnabled.get());
        assertFalse("Inner call should also see expansion disabled", innerSeenDisabled.get());

        // After both calls complete the flag must be back to enabled
        assertTrue("Expansion must be re‑enabled after nested withoutExpansion", Expressions.isEnabled());
    }

    /**
     * The {@code ENABLE} flag is thread‑local. Changes made in one thread must not affect another.
     */
    @Test
    public void testThreadLocalIsolation() throws Exception {
        final CountDownLatch readyLatch = new CountDownLatch(1);
        final CountDownLatch finishLatch = new CountDownLatch(1);
        final AtomicReference<Boolean> threadOneSeen = new AtomicReference<>();
        final AtomicReference<Boolean> threadTwoSeen = new AtomicReference<>();

        Thread threadOne = new Thread(() -> {
            // This thread disables expansion
            Expressions.withoutExpansion(() -> {
                threadOneSeen.set(Expressions.isEnabled()); // should be false
                readyLatch.countDown(); // signal that flag is set
                try {
                    // Wait until the second thread checks its own state
                    finishLatch.await();
                } catch (InterruptedException ignored) {
                }
            });
        });

        Thread threadTwo = new Thread(() -> {
            try {
                // Wait until threadOne has entered withoutExpansion
                readyLatch.await();
            } catch (InterruptedException ignored) {
            }
            // In this thread the flag should still be the default (true)
            threadTwoSeen.set(Expressions.isEnabled());
            finishLatch.countDown(); // allow threadOne to finish
        });

        threadOne.start();
        threadTwo.start();

        threadOne.join();
        threadTwo.join();

        assertFalse("Thread‑one should see expansion disabled inside withoutExpansion", threadOneSeen.get());
        assertTrue("Thread‑two must see expansion enabled (thread‑local isolation)", threadTwoSeen.get());

        // Main thread must also see the default enabled state
        assertTrue("Main thread must see expansion enabled after other threads finish", Expressions.isEnabled());
    }

    /**
     * Ensure that an exception thrown from the supplied {@link Runnable} does not leave the
     * thread‑local flag in a corrupted state.
     */
    @Test
    public void testExceptionDoesNotLeakFlag() {
        RuntimeException thrown = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                throw thrown;
            });
            fail("Exception should have propagated");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by the runnable", thrown, e);
        }

        // After the exception the flag must be cleared (i.e., enabled)
        assertTrue("Expansion must be re‑enabled after exception in withoutExpansion", Expressions.isEnabled());
    }
}
