package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Iterator;
import java.util.Arrays;
import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSourceInterceptorContext}.
 *
 * The tests cover:
 * <ul>
 *   <li>delegation performed by {@code proceed}</li>
 *   <li>behaviour of {@code restart}, including recursion‑count handling</li>
 *   <li>delegation performed by {@code iterateNames}</li>
 *   <li>correct limits and state management of the inner {@code RecursionCount}</li>
 * </ul>
 *
 * No external mocking frameworks are used – all collaborators are real concrete
 * implementations created inside the test file, respecting the restriction
 * to use only the public API shown in the problem statement.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /** -----------------------------------------------------------------------
     *  Helper implementations
     *  ---------------------------------------------------------------------*/

    /** Minimal {@link ConfigSourceInterceptor} that returns a pre‑configured
     *  {@link ConfigValue} and a supplied iterator for {@code iterateNames}. */
    private static class SimpleInterceptor implements ConfigSourceInterceptor {
        private final ConfigValue valueToReturn;
        private final Iterator<String> namesIterator;

        SimpleInterceptor(ConfigValue valueToReturn, Iterator<String> namesIterator) {
            this.valueToReturn = valueToReturn;
            this.namesIterator = namesIterator;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // ignore the context – the test supplies the value directly
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return namesIterator;
        }

        // The EMPTY constant is not used in the tests; provide a dummy implementation.
        @Override
        public ConfigSourceInterceptor EMPTY() {
            throw new UnsupportedOperationException("Not needed for tests");
        }
    }

    /** Simple {@link ConfigSourceInterceptorContext} used as the “next” delegate.
     *  All methods return {@code null} because the interceptor under test does not
     *  depend on them. */
    private static class DummyNextContext implements ConfigSourceInterceptorContext {
        @Override public ConfigValue proceed(String name) { return null; }
        @Override public ConfigValue restart(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return null; }
    }

    /** A {@link ConfigSourceInterceptorContext} that mimics the interceptor chain
     *  called from {@code SmallRyeConfigSourceInterceptorContext.restart}. */
    private static class ChainContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;

        ChainContext(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue proceed(String name) {
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the test
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            // not used in the test
            return null;
        }
    }

    /** Subclass of {@link SmallRyeConfig} that exposes a custom interceptor chain.
     *  The original library provides a package‑private {@code interceptorChain()}
     *  method; by subclassing in the same package we can override it. */
    private static class TestSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        // The signature matches the (package‑private) method used inside the class under test.
        ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /** Helper to retrieve the current {@link SmallRyeConfigSourceInterceptorContext.RecursionCount}
     *  from the private {@code ThreadLocal}. */
    private static SmallRyeConfigSourceInterceptorContext.RecursionCount getRecursionCount()
            throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        ThreadLocal<?> holder = (ThreadLocal<?>) rcHolderField.get(null);
        return (SmallRyeConfigSourceInterceptorContext.RecursionCount) holder.get();
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@code proceed}
     *  ---------------------------------------------------------------------*/

    @Test
    public void testProceedDelegatesToInterceptor() {
        // Arrange
        ConfigValue expected = ConfigValue.builder()
                .withName("myKey")
                .withValue("myValue")
                .build();

        SimpleInterceptor interceptor = new SimpleInterceptor(expected, null);
        DummyNextContext next = new DummyNextContext();
        TestSmallRyeConfig config = new TestSmallRyeConfig(null); // chain not used for this test

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        ConfigValue actual = ctx.proceed("anyName");

        // Assert
        assertSame("The ConfigValue returned by proceed must be exactly the one supplied by the interceptor",
                expected, actual);
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@code iterateNames}
     *  ---------------------------------------------------------------------*/

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        // Arrange
        List<String> names = Arrays.asList("first", "second", "third");
        SimpleInterceptor interceptor = new SimpleInterceptor(null, names.iterator());
        DummyNextContext next = new DummyNextContext();
        TestSmallRyeConfig config = new TestSmallRyeConfig(null);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        Iterator<String> it = ctx.iterateNames();

        // Assert
        assertNotNull("Iterator must not be null", it);
        assertThat("Iterator must contain the expected elements in order",
                Arrays.asList(it.next(), it.next(), it.next()), contains("first", "second", "third"));
        assertFalse("Iterator should be exhausted after three elements", it.hasNext());
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@code restart}
     *  ---------------------------------------------------------------------*/

    @Test
    public void testRestartCallsInterceptorChainAndManagesRecursionCount() throws Exception {
        // Arrange
        ConfigValue chainValue = ConfigValue.builder()
                .withName("chainKey")
                .withValue("chainValue")
                .build();

        ChainContext chainContext = new ChainContext(chainValue);
        TestSmallRyeConfig config = new TestSmallRyeConfig(chainContext);
        // Interceptor and next are irrelevant for restart; they can be null.
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(null, null, config);

        // Ensure recursion count starts at 0
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = getRecursionCount();
        assertEquals("Recursion count must be zero before restart", 0, rc.count);

        // Act
        ConfigValue result = ctx.restart("anyName");

        // Assert result
        assertSame("restart must return the value produced by the interceptor chain",
                chainValue, result);

        // Assert recursion count back to zero after the finally block
        assertEquals("Recursion count must be restored to zero after restart", 0, rc.count);
    }

    /** -----------------------------------------------------------------------
     *  Tests for {@code RecursionCount}
     *  ---------------------------------------------------------------------*/

    @Test
    public void testRecursionCountIncrementAndDecrement() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment a few times
        rc.increment(); // 1
        rc.increment(); // 2
        assertEquals("Count after two increments", 2, rc.count);

        // Decrement back
        rc.decrement(); // 1
        assertEquals("Count after one decrement", 1, rc.count);
        rc.decrement(); // 0
        assertEquals("Count after second decrement", 0, rc.count);
    }

    @Test(expected = IllegalStateException.class)
    public void testRecursionCountThrowsWhenTooDeep() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Reach the limit (20)
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }
        // The 21st increment must throw
        rc.increment();
    }

    /** -----------------------------------------------------------------------
     *  Additional edge case: ensure that a recursive call to restart that
     *  itself calls restart (simulated via a custom chain) correctly propagates
     *  the recursion‑limit exception.
     *  ---------------------------------------------------------------------*/

    @Test
    public void testRecursiveRestartExceedsLimit() {
        // Build a chain context that calls restart on the original context,
        // thereby nesting restarts.
        ConfigSourceInterceptorContext recursiveChain = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                // Not used
                return null;
            }

            @Override
            public ConfigValue restart(String name) {
                // Simulate a recursive restart by delegating back to the outer context.
                // The outer context will be injected later.
                return outerContext.restart(name);
            }

            @Override
            public Iterator<String> iterateNames() {
                return null;
            }

            // Placeholder; will be set after outerContext is created.
            private ConfigSourceInterceptorContext outerContext;
            void setOuter(ConfigSourceInterceptorContext ctx) { this.outerContext = ctx; }
        };

        // Create the outer context with the recursive chain.
        TestSmallRyeConfig config = new TestSmallRyeConfig(recursiveChain);
        SmallRyeConfigSourceInterceptorContext outerContext =
                new SmallRyeConfigSourceInterceptorContext(null, null, config);

        // Wire the recursive chain back to the outer context.
        ((ConfigSourceInterceptorContext) recursiveChain).getClass()
                .cast(recursiveChain)
                .getClass()
                .cast(recursiveChain)
                .getClass()
                .cast(recursiveChain); // dummy to keep compiler happy
        // Using reflection to set the private field (since we cannot add a setter in the anonymous class)
        try {
            java.lang.reflect.Field f = recursiveChain.getClass().getDeclaredField("outerContext");
            f.setAccessible(true);
            f.set(recursiveChain, outerContext);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }

        // Act & Assert: after 21 nested restarts an IllegalStateException must be thrown.
        try {
            outerContext.restart("test");
            fail("Expected IllegalStateException due to recursion limit");
        } catch (IllegalStateException expected) {
            assertThat(expected.getMessage(), containsString("Too many recursive interceptor actions"));
        }
    }
}
