package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * <p>Each public method is exercised for:
 * <ul>
 *   <li>normal behaviour</li>
 *   <li>edge cases (nested calls, already‑disabled state)</li>
 *   <li>exception handling (ensuring the thread‑local flag is always cleared)</li>
 * </ul>
 */
public class ExpressionsTest {

    /**
     * The private constructor must not be callable; it should throw
     * {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void constructor_isNotInstantiable() throws Exception {
        // Use reflection to bypass the private modifier.
        java.lang.reflect.Constructor<Expressions> ctor =
                Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ctor.newInstance();
    }

    /**
     * By default the thread‑local flag is not set, so {@link Expressions#isEnabled()}
     * must return {@code true}.
     */
    @Test
    public void isEnabled_defaultsToTrue() {
        // Ensure no leftover state from previous tests.
        Expressions.withoutExpansion(() -> {});
        assertTrue(Expressions.isEnabled());
    }

    /**
     * When {@code withoutExpansion} is entered while expansion is enabled,
     * the flag is temporarily set to {@code false} for the duration of the
     * supplied action and cleared afterwards.
     */
    @Test
    public void withoutExpansion_supplier_disablesTemporarily() {
        assertTrue("Pre‑condition: expansion must be enabled", Expressions.isEnabled());

        AtomicBoolean insideFlag = new AtomicBoolean();
        String result = Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be false.
            insideFlag.set(!Expressions.isEnabled());
            return "value";
        });

        assertEquals("value", result);
        assertTrue("The flag must be false inside the supplier", insideFlag.get());
        assertTrue("After execution the flag must be cleared (defaults to true)",
                Expressions.isEnabled());
    }

    /**
     * The {@code Runnable} overload forwards to the {@code Supplier} overload.
     * This test verifies that the runnable is executed exactly once and that
     * the expansion flag behaves identically to the supplier version.
     */
    @Test
    public void withoutExpansion_runnable_executesExactlyOnce() {
        AtomicBoolean executed = new AtomicBoolean(false);
        AtomicBoolean flagSeen = new AtomicBoolean(false);

        Expressions.withoutExpansion(() -> {
            executed.set(true);
            flagSeen.set(!Expressions.isEnabled());
        });

        assertTrue("Runnable must have been executed", executed.get());
        assertTrue("Flag must have been false inside the runnable", flagSeen.get());
        assertTrue("Flag must be restored after runnable", Expressions.isEnabled());
    }

    /**
     * Nested calls: an outer {@code withoutExpansion} disables expansion,
     * an inner call sees expansion already disabled and therefore must not
     * modify the thread‑local flag. After both calls finish the flag must be
     * cleared.
     */
    @Test
    public void withoutExpansion_nestedCalls_behaveCorrectly() {
        AtomicReference<Boolean> outerSeen = new AtomicReference<>();
        AtomicReference<Boolean> innerSeen = new AtomicReference<>();

        Expressions.withoutExpansion(() -> {
            outerSeen.set(!Expressions.isEnabled()); // should be true (disabled)

            // Inner call – expansion already disabled.
            Expressions.withoutExpansion(() -> {
                innerSeen.set(!Expressions.isEnabled()); // should also be true
                return null;
            });
            return null;
        });

        assertTrue("Outer call must see expansion disabled", outerSeen.get());
        assertTrue("Inner call must see expansion disabled", innerSeen.get());
        assertTrue("Flag must be restored after nested calls", Expressions.isEnabled());
    }

    /**
     * When expansion is already disabled (the thread‑local flag is {@code false}),
     * {@code withoutExpansion} must execute the supplier without touching the
     * thread‑local variable. The flag stays {@code false} after the call.
     */
    @Test
    public void withoutExpansion_whenAlreadyDisabled_doesNotAlterFlag() {
        // Manually disable expansion for this thread.
        Expressions.withoutExpansion(() -> {
            // Inside this block expansion is disabled.
            assertFalse("Expansion must be disabled inside manual block", Expressions.isEnabled());

            // Call withoutExpansion again; it should detect the disabled state.
            AtomicBoolean flagDuringInner = new AtomicBoolean();
            String innerResult = Expressions.withoutExpansion(() -> {
                flagDuringInner.set(!Expressions.isEnabled()); // should be true (still disabled)
                return "inner";
            });

            assertEquals("inner", innerResult);
            assertTrue("Inner call must see expansion still disabled", flagDuringInner.get());

            // After inner call the flag must still be disabled because the outer
            // withoutExpansion has not yet cleaned it up.
            assertFalse("Expansion must still be disabled after inner call", Expressions.isEnabled());

            return null;
        });

        // After the outer block the flag is cleared, returning to the default true.
        assertTrue("Expansion must be restored after outer block", Expressions.isEnabled());
    }

    /**
     * If the supplier throws a runtime exception, the flag must still be cleared
     * so that subsequent calls see the default enabled state.
     */
    @Test
    public void withoutExpansion_supplierException_clearsFlag() {
        RuntimeException expected = new RuntimeException("boom");
        try {
            Expressions.withoutExpansion(() -> {
                // Inside the supplier the flag is disabled.
                assertFalse("Expansion must be disabled inside supplier", Expressions.isEnabled());
                throw expected;
            });
            fail("Exception from supplier should have propagated");
        } catch (RuntimeException e) {
            assertSame("Propagated exception must be the original one", expected, e);
        }

        // After the exception the thread‑local flag must be removed.
        assertTrue("Expansion must be re‑enabled after exception", Expressions.isEnabled());
    }

    /**
     * Verify that the {@code Runnable} overload also propagates exceptions and
     * cleans up the flag.
     */
    @Test
    public void withoutExpansion_runnableException_clearsFlag() {
        IllegalStateException expected = new IllegalStateException("oops");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Expansion must be disabled inside runnable", Expressions.isEnabled());
                throw expected;
            });
            fail("Exception from runnable should have propagated");
        } catch (IllegalStateException e) {
            assertSame("Propagated exception must be the original one", expected, e);
        }

        assertTrue("Expansion must be re‑enabled after runnable exception", Expressions.isEnabled());
    }
}
