package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * The suite covers:
 *   • Normal behaviour of each public method,
 *   • Edge‑cases such as re‑entrancy, exception safety,
 *   • Thread‑local isolation,
 *   • Null‑argument handling,
 *   • The private constructor contract.
 */
public class ExpressionsTest {

    /* -------------------------------------------------------------
     *  1.  Public API – basic usage
     * ------------------------------------------------------------- */

    @Test
    public void testIsEnabled_DefaultIsTrue() {
        // No prior call to withoutExpansion – the thread‑local flag is unset.
        assertTrue("Default state must be enabled", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnable_ExecutesActionAndRestoresFlag() {
        final AtomicBoolean ran = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> ran.set(true));

        assertTrue("Runnable must have been executed", ran.get());
        // after the call the flag must be cleared → isEnabled() returns true again
        assertTrue("Flag must be restored after withoutExpansion", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplier_ReturnsValueAndRestoresFlag() {
        final String expected = "hello";
        String result = Expressions.withoutExpansion(() -> expected);

        assertEquals("Supplier must return its value", expected, result);
        assertTrue("Flag must be restored after withoutExpansion", Expressions.isEnabled());
    }

    @Test(expected = UnsupportedOperationException.class)
    public void testConstructorThrowsUnsupportedOperationException() throws Exception {
        Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance(); // should throw
    }

    /* -------------------------------------------------------------
     *  2.  Edge‑case: re‑entrancy (nested withoutExpansion)
     * ------------------------------------------------------------- */

    @Test
    public void testNestedWithoutExpansion_InnerSeesFlagDisabled() {
        final AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            // Outer call has disabled expansion → isEnabled() should be false
            assertFalse("Outer call must have disabled expansion", Expressions.isEnabled());

            // Nested call – flag already false, should stay false inside
            Expressions.withoutExpansion(() -> {
                innerSeenDisabled.set(!Expressions.isEnabled()); // should be true
                return null;
            });
        });

        assertTrue("Inner call must have observed disabled flag", innerSeenDisabled.get());
        // After both calls the flag must be cleared
        assertTrue("Flag must be restored after nested calls", Expressions.isEnabled());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case: exception safety – flag must be cleared even
     *                when the supplied code throws.
     * ------------------------------------------------------------- */

    @Test
    public void testWithoutExpansionSupplier_ExceptionClearsFlag() {
        final RuntimeException thrown = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the supplier the flag is disabled
                assertFalse("Flag must be disabled inside supplier", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception from supplier must propagate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", thrown, e);
        }

        // After the exception the thread‑local must have been removed
        assertTrue("Flag must be restored after exception", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnable_ExceptionClearsFlag() {
        final RuntimeException thrown = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Flag must be disabled inside runnable", Expressions.isEnabled());
                throw thrown;
            });
            fail("Exception from runnable must propagate");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", thrown, e);
        }
        assertTrue("Flag must be restored after exception", Expressions.isEnabled());
    }

    /* -------------------------------------------------------------
     *  4.  Edge‑case: thread‑local isolation across threads
     * ------------------------------------------------------------- */

    @Test
    public void testThreadIsolation_DisableInOtherThreadDoesNotAffectCurrentThread() throws Exception {
        // Main thread should see enabled by default
        assertTrue("Main thread starts enabled", Expressions.isEnabled());

        Thread worker = new Thread(() -> {
            // Inside worker we disable expansion
            Expressions.withoutExpansion(() -> {
                assertFalse("Worker thread must see flag disabled", Expressions.isEnabled());
                // Sleep a little to keep the thread alive while main checks its own flag
                try { Thread.sleep(200); } catch (InterruptedException ignored) {}
            });
        });
        worker.start();
        // Give the worker a moment to enter withoutExpansion
        Thread.sleep(50);
        // Main thread must still see enabled
        assertTrue("Main thread must remain enabled while worker disabled", Expressions.isEnabled());
        worker.join();
        // After worker finishes, main thread still enabled
        assertTrue("Main thread remains enabled after worker finishes", Expressions.isEnabled());
    }

    /* -------------------------------------------------------------
     *  5.  Edge‑case: null arguments (JDK will throw NPE)
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionRunnable_NullArgument() {
        Expressions.withoutExpansion((Runnable) null);
    }

    @Test(expected = NullPointerException.class)
    public void testWithoutExpansionSupplier_NullArgument() {
        Expressions.<String>withoutExpansion((Supplier<String>) null);
    }
}
