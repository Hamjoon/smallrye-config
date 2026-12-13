package io.smallrye.config;

// Required imports
import io.smallrye.config.Expressions;
import org.junit.Before;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class ExpressionsTest {

    /**
     * Ensure the thread‑local used by {@link Expressions} is cleared before every test.
     * This guarantees test isolation even if a previous test left state behind.
     */
    @Before
    public void clearThreadLocal() throws Exception {
        java.lang.reflect.Field f = Expressions.class.getDeclaredField("ENABLE");
        f.setAccessible(true);
        ThreadLocal<?> tl = (ThreadLocal<?>) f.get(null);
        tl.remove(); // clears any value for the current thread
    }

    /* -------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------- */

    @Test
    public void testIsEnabledDefault() {
        // By default the thread‑local is not set → should be true
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionRunnable() {
        final boolean[] called = { false };
        Expressions.withoutExpansion(() -> called[0] = true);
        assertTrue("Runnable must have been executed", called[0]);
    }

    @Test
    public void testWithoutExpansionSupplier() {
        String result = Expressions.withoutExpansion(() -> "hello");
        assertEquals("hello", result);
    }

    /* -------------------------------------------------
     *  Edge‑case / exception tests
     * ------------------------------------------------- */

    @Test
    public void testFlagIsDisabledDuringSupplier() {
        Expressions.withoutExpansion(() -> {
            // Inside the supplier the flag must be false
            assertFalse("Flag must be false inside withoutExpansion", Expressions.isEnabled());
            return null;
        });
        // After execution the flag must be restored to true
        assertTrue("Flag must be true after withoutExpansion", Expressions.isEnabled());
    }

    @Test(expected = IllegalStateException.class)
    public void testSupplierExceptionPropagatesAndStateRestored() {
        try {
            Expressions.withoutExpansion(() -> {
                assertFalse(Expressions.isEnabled()); // flag is false inside
                throw new IllegalStateException("boom");
            });
        } finally {
            // Even though exception was thrown, the flag must be back to default (true)
            assertTrue("Flag must be true after exception", Expressions.isEnabled());
        }
    }

    @Test
    public void testNestedWithoutExpansion() {
        Expressions.withoutExpansion(() -> {
            // outer: flag is false
            assertFalse(Expressions.isEnabled());

            // inner call – flag already false, should just execute supplier
            String inner = Expressions.withoutExpansion(() -> {
                // still false inside inner
                assertFalse(Expressions.isEnabled());
                return "inner";
            });
            assertEquals("inner", inner);
            // after inner returns, still inside outer, flag stays false
            assertFalse(Expressions.isEnabled());
            return null;
        });
        // after outer finishes, flag restored
        assertTrue(Expressions.isEnabled());
    }

    @Test
    public void testWithoutExpansionWhenAlreadyDisabledViaReflection() throws Exception {
        // Force the thread‑local to false using reflection
        java.lang.reflect.Field f = Expressions.class.getDeclaredField("ENABLE");
        f.setAccessible(true);
        ThreadLocal<Boolean> tl = (ThreadLocal<Boolean>) f.get(null);
        tl.set(Boolean.FALSE);

        try {
            // Since isEnabled() now returns false, the method must take the else‑branch
            String value = Expressions.withoutExpansion(() -> "direct");
            assertEquals("direct", value);
            // Flag must stay false (the method does not remove it)
            assertFalse(Expressions.isEnabled());
        } finally {
            // Clean up the thread‑local for other tests
            tl.remove();
        }
    }
}
