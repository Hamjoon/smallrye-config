package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Unit tests for {@link SmallRyeConfigSourceInterceptorContext}.
 *
 * The tests purposefully create minimal concrete implementations of the
 * library interfaces instead of using mocks, as required by the task
 * description.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /** Simple {@link ConfigValue} used in many tests. */
    private static final ConfigValue TEST_VALUE = ConfigValue.builder()
            .withName("my.prop")
            .withValue("myValue")
            .build();

    /** Simple interceptor that always returns {@link #TEST_VALUE} and a supplied iterator. */
    private static class TestInterceptor implements ConfigSourceInterceptor {
        private final Iterator<String> namesIter;

        TestInterceptor(Iterator<String> namesIter) {
            this.namesIter = namesIter;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // ignore the context and name – always return the same value
            return TEST_VALUE;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return namesIter;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} used to stub the interceptor chain. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;

        SimpleContext(ConfigValue value) {
            this.valueToReturn = value;
        }

        @Override
        public ConfigValue proceed(String name) {
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Subclass of {@link SmallRyeConfig} that returns a controllable interceptor chain. */
    private static class TestConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        @Override
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /** Helper to create a context under test with the supplied interceptor and config. */
    private SmallRyeConfigSourceInterceptorContext createContext(
            ConfigSourceInterceptor interceptor,
            ConfigSourceInterceptorContext next,
            SmallRyeConfig config) {
        return new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method signatures (extracted for reference)                   */
    /* ---------------------------------------------------------------------- */
    // ConfigValue proceed(String name)
    // ConfigValue restart(String name)
    // Iterator<String> iterateNames()

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testProceedDelegatesToInterceptor() {
        // Arrange
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());
        SmallRyeConfig config = new SmallRyeConfig(); // real instance, not used in this test
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        // Act
        ConfigValue result = ctx.proceed("any.name");

        // Assert
        assertSame("proceed should return the value supplied by the interceptor", TEST_VALUE, result);
    }

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        // Arrange
        List<String> expectedNames = new ArrayList<>();
        expectedNames.add("a");
        expectedNames.add("b");
        TestInterceptor interceptor = new TestInterceptor(expectedNames.iterator());
        SmallRyeConfig config = new SmallRyeConfig();
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        // Act
        Iterator<String> iter = ctx.iterateNames();

        // Assert
        List<String> actual = new ArrayList<>();
        iter.forEachRemaining(actual::add);
        assertEquals("Names iterator should forward the iterator supplied by the interceptor",
                expectedNames, actual);
    }

    @Test
    public void testRestartInvokesConfigInterceptorChain() {
        // Arrange
        ConfigValue chainValue = ConfigValue.builder()
                .withName("restart.prop")
                .withValue("restartValue")
                .build();

        SimpleContext chainContext = new SimpleContext(chainValue);
        TestConfig config = new TestConfig(chainContext);
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());

        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        // Act
        ConfigValue result = ctx.restart("ignored");

        // Assert
        assertSame("restart should return the value produced by config.interceptorChain().proceed",
                chainValue, result);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case / exception tests                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRecursionCountOverflowThrowsException() throws Exception {
        // Arrange
        // Build a context whose restart will be called while the RecursionCount
        // is already at its maximum (20).  We achieve this by directly setting the
        // private count field via reflection.
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());
        SimpleContext dummyChain = new SimpleContext(TEST_VALUE);
        TestConfig config = new TestConfig(dummyChain);
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        // Obtain the ThreadLocal holder and its RecursionCount instance
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class
                .getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        Object recursionCount = rcHolder.get();

        // Set its internal count to the limit (20)
        Field countField = recursionCount.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(recursionCount, 20);

        // Act & Assert
        try {
            ctx.restart("any");
            fail("Expected IllegalStateException due to recursion limit overflow");
        } catch (IllegalStateException e) {
            assertThat(e.getMessage(), containsString("Too many recursive interceptor actions"));
        } finally {
            // Reset the count to avoid side effects for other tests
            countField.setInt(recursionCount, 0);
        }
    }

    @Test
    public void testRecursionCountDecrementsEvenWhenExceptionIsThrown() throws Exception {
        // Arrange
        // Create a Config that throws an exception from its interceptorChain().proceed()
        ConfigSourceInterceptorContext explodingChain = new ConfigSourceInterceptorContext() {
            @Override public ConfigValue proceed(String name) { throw new RuntimeException("boom"); }
            @Override public ConfigValue restart(String name) { throw new RuntimeException("boom"); }
            @Override public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        TestConfig config = new TestConfig(explodingChain);
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        // Obtain RecursionCount instance via reflection
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class
                .getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        Object recursionCount = rcHolder.get();
        Field countField = recursionCount.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(recursionCount, 0); // ensure clean start

        // Act
        try {
            ctx.restart("any");
            fail("Expected RuntimeException from the chain");
        } catch (RuntimeException ignored) {
            // expected
        }

        // Assert: count must be back to zero after the finally block
        int finalCount = countField.getInt(recursionCount);
        assertEquals("RecursionCount must be decremented back to zero even after exception",
                0, finalCount);
    }

    /* ---------------------------------------------------------------------- */
    /*  Additional sanity checks                                              */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testProceedWithNullNextContextDoesNotThrow() {
        // Even when the 'next' context is null, the interceptor we provide does
        // not use it, so the call should succeed.
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());
        SmallRyeConfig config = new SmallRyeConfig();
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        ConfigValue result = ctx.proceed("any");
        assertSame(TEST_VALUE, result);
    }

    @Test
    public void testIterateNamesWhenInterceptorProvidesEmptyIterator() {
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyIterator());
        SmallRyeConfig config = new SmallRyeConfig();
        SmallRyeConfigSourceInterceptorContext ctx = createContext(interceptor, null, config);

        Iterator<String> it = ctx.iterateNames();
        assertFalse("Iterator should be empty", it.hasNext());
    }
}
