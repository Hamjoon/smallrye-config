package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Supplier;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

public class ExpressionsTest {

    @Test
    public void testIsEnabledDefaultTrue() {
        // No thread‑local value has been set yet, should be true
        assertTrue("Expressions.isEnabled() should be true by default", Expressions.isEnabled());
    }

    @Test
    public void testIsEnabledWhenDisabled() {
        // Manually set the thread‑local to false and verify the result
        try {
            // Use withoutExpansion to set the flag to false for the current thread
            Expressions.withoutExpansion(() -> {
                assertFalse("Inside withoutExpansion the flag must be false", Expressions.isEnabled());
                // Inside the lambda we can also set it back to true to ensure restoration later
                return null;
            });
            // After the block the flag must be restored to the default (true)
            assertTrue("After withoutExpansion the flag must be restored to true", Expressions.isEnabled());
        } finally {
            // Ensure clean state for other tests
            // (Expressions removes the thread‑local in the finally block, so nothing is required here)
        }
    }

    @Test
    public void testWithoutExpansionRunnableExecutesActionAndRestoresState() {
        AtomicBoolean ran = new AtomicBoolean(false);
        AtomicBoolean innerSeenDisabled = new AtomicBoolean(false);

        Runnable action = () -> {
            ran.set(true);
            // Inside the runnable the expansion must be disabled
            innerSeenDisabled.set(!Expressions.isEnabled());
        };

        // At this point expansion is enabled
        assertTrue(Expressions.isEnabled());

        Expressions.withoutExpansion(action);

        // Verify the runnable was executed
        assertTrue("Runnable should have been executed", ran.get());
        // Verify that inside the runnable the expansion flag was false
        assertTrue("Inside the runnable Expressions.isEnabled() must be false", innerSeenDisabled.get());
        // After execution the flag must be restored to true
        assertTrue("After withoutExpansion the flag must be true again", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnableWhenAlreadyDisabled() {
        // First disable expansion
        Expressions.withoutExpansion(() -> {
            // Inside this block expansion is disabled
            assertFalse(Expressions.isEnabled());

            // Call withoutExpansion again – it should detect that expansion is already disabled
            AtomicBoolean innerRan = new AtomicBoolean(false);
            Expressions.withoutExpansion(() -> {
                innerRan.set(true);
                // The flag must stay disabled
                assertFalse(Expressions.isEnabled());
            });

            assertTrue("Inner runnable must have run", innerRan.get());
        });

        // After the outer block the flag must be restored
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplierReturnsValueAndRestoresState() {
        Supplier<String> supplier = () -> {
            // Inside the supplier expansion must be disabled
            assertFalse("Inside supplier, expansion should be disabled", Expressions.isEnabled());
            return "result";
        };

        // Ensure we start enabled
        assertTrue(Expressions.isEnabled());

        String value = Expressions.withoutExpansion(supplier);

        assertEquals("Supplier should return its value", "result", value);
        // After the call the flag must be back to true
        assertTrue("After withoutExpansion, expansion must be true again", Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionSupplierWhenAlreadyDisabled() {
        // Disable once
        Expressions.withoutExpansion(() -> {
            assertFalse(Expressions.isEnabled());

            // Now call withoutExpansion again; the supplier should be executed without changing the flag
            AtomicReference<String> result = new AtomicReference<>();
            Supplier<String> innerSupplier = () -> {
                // Flag must still be false
                assertFalse(Expressions.isEnabled());
                result.set("inner");
                return "inner";
            };
            String innerResult = Expressions.withoutExpansion(innerSupplier);
            assertEquals("inner", innerResult);
            assertEquals("inner", result.get());
        });

        // Finally, flag restored
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testConstructorThrowsUnsupportedOperationException() throws Exception {
        Constructor<Expressions> ctor = Expressions.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        try {
            ctor.newInstance();
            fail("Constructor should have thrown UnsupportedOperationException");
        } catch (InvocationTargetException e) {
            assertTrue(e.getCause() instanceof UnsupportedOperationException);
        }
    }

    @Test
    public void testThreadLocalIsolationBetweenThreads() throws Exception {
        // Main thread: should be enabled by default
        assertTrue(Expressions.isEnabled());

        final AtomicReference<Boolean> childResult = new AtomicReference<>();
        Thread child = new Thread(() -> {
            // In child thread, disable using withoutExpansion and check visibility inside
            Expressions.withoutExpansion(() -> {
                childResult.set(Expressions.isEnabled()); // should be false inside
            });
            // After block, should be true again in child
            childResult.compareAndSet(false, Expressions.isEnabled());
        });
        child.start();
        child.join();

        // Verify that inside the child thread the flag was false at some point
        assertEquals("Child thread should have seen disabled flag", Boolean.FALSE, childResult.get());

        // Ensure main thread still sees true
        assertTrue(Expressions.isEnabled());
    }
}
