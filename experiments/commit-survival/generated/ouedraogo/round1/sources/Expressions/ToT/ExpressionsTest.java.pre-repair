package io.smallrye.config;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Comprehensive JUnit‑4 test suite for {@link Expressions}.
 *
 * <p>This suite covers:
 * <ul>
 *   <li>the private constructor – it must throw {@link UnsupportedOperationException}</li>
 *   <li>{@link Expressions#isEnabled()} – default behaviour and interaction with the thread‑local flag</li>
 *   <li>{@link Expressions#withoutExpansion(Runnable)} – execution, state handling and nesting</li>
 *   <li>{@link Expressions#withoutExpansion(Supplier)} – return values, exception handling and state restoration</li>
 * </ul>
 *
 * <p>All tests use only the public API of {@code Expressions} and the JUnit‑4 / Hamcrest libraries
 * that are allowed by the prompt. No external mocking frameworks are required.</p>
 */
public class ExpressionsTest {

    /**
     * The private constructor must be inaccessible and, if forced via reflection,
     * must throw {@link UnsupportedOperationException}.
     */
    @Test(expected = UnsupportedOperationException.class)
    public void testConstructorThrowsException() throws Exception {
        Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
        } catch (InvocationTargetException e) {
            // unwrap the target exception – JUnit will see the original cause
            throw (Exception) e.getCause();
        }
    }

    /**
     * By default the thread‑local flag is {@code null}, therefore {@code isEnabled()}
     * should return {@code true}.
     */
    @Test
    public void testIsEnabledDefaultTrue() {
        // Ensure no previous test left a value in the thread‑local
        // (Expressions does not provide a public reset, but a fresh thread is used for each test)
        assertTrue("Expressions should be enabled when no flag is set", Expressions.isEnabled());
    }

    /**
     * Inside a {@code withoutExpansion(...)} block the flag must be {@code false},
     * and after the block it must be restored to {@code true}.
     */
    @Test
    public void testIsEnabledWithinWithoutExpansion() {
        assertTrue("Pre‑condition: enabled", Expressions.isEnabled());

        Expressions.withoutExpansion(() -> {
            assertFalse("Inside withoutExpansion the flag must be false", Expressions.isEnabled());
        });

        assertTrue("After withoutExpansion the flag must be restored to true", Expressions.isEnabled());
    }

    /**
     * Verify that the {@code Runnable} variant executes the supplied action exactly once.
     */
    @Test
    public void testWithoutExpansionRunnableExecutes() {
        AtomicBoolean ran = new AtomicBoolean(false);
        Expressions.withoutExpansion(() -> ran.set(true));
        assertTrue("Runnable should have been executed", ran.get());
    }

    /**
     * Verify that the {@code Supplier<T>} variant returns the supplied value,
     * disables expansion during the call and restores the original state afterwards.
     */
    @Test
    public void testWithoutExpansionSupplierReturnsValue() {
        String result = Expressions.withoutExpansion(() -> {
            assertFalse("Flag must be false while supplier runs", Expressions.isEnabled());
            return "expected";
        });

        assertEquals("Supplier must return the provided value", "expected", result);
        assertTrue("Flag must be restored after supplier execution", Expressions.isEnabled());
    }

    /**
     * Nested calls to {@code withoutExpansion} must not interfere with each other.
     * The innermost call should see the flag already disabled.
     */
    @Test
    public void testWithoutExpansionNestedCalls() {
        Expressions.withoutExpansion(() -> {
            assertFalse("Outer call disables expansion", Expressions.isEnabled());

            // inner call: since expansion is already disabled, the flag must stay false
            Expressions.withoutExpansion(() -> {
                assertFalse("Inner call sees expansion still disabled", Expressions.isEnabled());
                return null;
            });

            // still disabled after inner call
            assertFalse("After inner call, still disabled", Expressions.isEnabled());
            return null;
        });

        // after outer call everything must be back to enabled
        assertTrue("After nested calls, expansion must be re‑enabled", Expressions.isEnabled());
    }

    /**
     * If the supplied {@code Supplier} throws, the thread‑local flag must be cleared
     * (i.e. {@code isEnabled()} must return {@code true}) to avoid leaking a disabled state.
     */
    @Test
    public void testWithoutExpansionSupplierExceptionClearsThreadLocal() {
        RuntimeException thrown = new RuntimeException("intentional");
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse("Flag must be false before exception", Expressions.isEnabled());
                throw thrown;
            });
            fail("Supplier should have thrown");
        } catch (RuntimeException e) {
            assertSame("Caught exception must be the one thrown by the supplier", thrown, e);
        }

        // After the exception the flag must be back to its default (enabled)
        assertTrue("Flag must be restored to enabled after exception", Expressions.isEnabled());
    }

    /**
     * When {@code isEnabled()} is already {@code false}, calling {@code withoutExpansion}
     * must *not* modify the thread‑local state (i.e. it must not set or remove the value).
     * This is verified by checking that the flag stays {@code false} after the call.
     */
    @Test
    public void testWithoutExpansionWhenAlreadyDisabled() {
        // Manually disable expansion using the public API (a nested call)
        Expressions.withoutExpansion(() -> {
            // At this point the flag is false
            assertFalse("Flag should be false inside first withoutExpansion", Expressions.isEnabled());

            // Call withoutExpansion again – it should detect that expansion is already disabled
            // and simply run the supplier without touching the ThreadLocal
            Expressions.withoutExpansion(() -> {
                assertFalse("Flag must remain false inside nested call", Expressions.isEnabled());
                return null;
            });

            // Still false after the nested call
            assertFalse("Flag must stay false after nested withoutExpansion", Expressions.isEnabled());
            return null;
        });

        // Finally the flag must be restored to true
        assertTrue("Flag must be true after outermost call", Expressions.isEnabled());
    }
}
