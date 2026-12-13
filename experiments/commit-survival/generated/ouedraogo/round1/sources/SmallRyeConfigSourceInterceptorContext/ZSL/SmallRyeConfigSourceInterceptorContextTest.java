package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;
import java.lang.reflect.Field;

/**
 * Unit tests for {@link SmallRyeConfigSourceInterceptorContext}.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /* ---------------------------------------------------------------------- */
    /* Helper implementations                                                  */
    /* ---------------------------------------------------------------------- */

    /**
     * Simple {@link ConfigSourceInterceptor} that records the arguments it receives
     * and returns a pre‑configured {@link ConfigValue}.
     */
    static class TestInterceptor implements ConfigSourceInterceptor {
        ConfigSourceInterceptorContext capturedContext;
        String capturedName;
        ConfigValue valueToReturn;
        Iterator<String> namesToReturn = Collections.emptyIterator();

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            this.capturedContext = context;
            this.capturedName = name;
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            this.capturedContext = context;
            return namesToReturn;
        }

        // The EMPTY field is not used in the tests; we provide a dummy implementation.
        @Override
        public ConfigSourceInterceptor EMPTY() {
            return this;
        }
    }

    /**
     * Minimal {@link ConfigSourceInterceptorContext} used as the {@code next}
     * element in the interceptor chain. All methods simply return {@code null}
     * or empty iterators – they are not exercised directly in the tests.
     */
    static class DummyNextContext implements ConfigSourceInterceptorContext {
        @Override
        public ConfigValue proceed(String name) {
            return null;
        }

        @Override
        public ConfigValue restart(String name) {
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * A {@link ConfigSourceInterceptorContext} that represents the *final* chain
     * used by {@link SmallRyeConfigSourceInterceptorContext#restart(String)}.
     */
    static class FinalChainContext implements ConfigSourceInterceptorContext {
        ConfigValue valueToReturn;

        FinalChainContext(ConfigValue value) {
            this.valueToReturn = value;
        }

        @Override
        public ConfigValue proceed(String name) {
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used for this test.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Subclass of {@link SmallRyeConfig} that overrides {@code interceptorChain()}
     * so that we can control the result of {@code config.interceptorChain().proceed(name)}.
     */
    static class TestSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        @Override
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for proceed()                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testProceedDelegatesToInterceptor() {
        // Arrange
        TestInterceptor interceptor = new TestInterceptor();
        ConfigValue expected = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .build();
        interceptor.valueToReturn = expected;

        DummyNextContext next = new DummyNextContext();
        TestSmallRyeConfig config = new TestSmallRyeConfig(null); // config not used for proceed

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        ConfigValue actual = ctx.proceed("my.prop");

        // Assert
        assertSame("proceed must return the ConfigValue produced by the interceptor",
                expected, actual);
        assertSame("interceptor must receive the original next context",
                next, interceptor.capturedContext);
        assertEquals("interceptor must receive the correct property name", "my.prop", interceptor.capturedName);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for iterateNames()                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        // Arrange
        TestInterceptor interceptor = new TestInterceptor();
        List<String> names = new ArrayList<>();
        names.add("first");
        names.add("second");
        interceptor.namesToReturn = names.iterator();

        DummyNextContext next = new DummyNextContext();
        TestSmallRyeConfig config = new TestSmallRyeConfig(null);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        Iterator<String> it = ctx.iterateNames();

        // Assert
        List<String> collected = new ArrayList<>();
        it.forEachRemaining(collected::add);
        assertThat(collected, contains("first", "second"));
        assertSame("interceptor must receive the same next context for iterateNames",
                next, interceptor.capturedContext);
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for restart()                                                    */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRestartInvokesConfigInterceptorChainAndManagesRecursionCount() throws Exception {
        // Arrange
        ConfigValue expected = ConfigValue.builder()
                .withName("restart.prop")
                .withValue("restartValue")
                .build();

        FinalChainContext finalChain = new FinalChainContext(expected);
        TestSmallRyeConfig config = new TestSmallRyeConfig(finalChain);

        // The interceptor and next are irrelevant for restart – they can be null.
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(null, null, config);

        // Ensure the recursion count starts at zero
        resetRecursionCount();

        // Act
        ConfigValue actual = ctx.restart("restart.prop");

        // Assert
        assertSame("restart must return the value produced by the config's interceptor chain",
                expected, actual);
        assertEquals("Recursion count must be back to zero after successful restart",
                0, getRecursionCount());
    }

    @Test
    public void testRestartRestoresRecursionCountEvenWhenExceptionIsThrown() throws Exception {
        // Arrange
        RuntimeException failure = new RuntimeException("boom");
        ConfigSourceInterceptorContext failingChain = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                throw failure;
            }

            @Override
            public ConfigValue restart(String name) {
                return null;
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.emptyIterator();
            }
        };
        TestSmallRyeConfig config = new TestSmallRyeConfig(failingChain);
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(null, null, config);

        resetRecursionCount();

        // Act & Assert
        try {
            ctx.restart("any");
            fail("Exception expected from the underlying chain");
        } catch (RuntimeException e) {
            assertSame(failure, e);
        }
        assertEquals("Recursion count must be restored to zero even after an exception",
                0, getRecursionCount());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for RecursionCount                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testRecursionCountIncrementAndDecrement() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc =
                new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment a few times
        rc.increment();
        rc.increment();
        assertEquals(2, rc.count);

        // Decrement
        rc.decrement();
        assertEquals(1, rc.count);
    }

    @Test
    public void testRecursionCountOverflowThrowsException() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc =
                new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment up to the limit (20)
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }
        assertEquals(20, rc.count);

        // The 21st increment must fail
        IllegalStateException ex = assertThrows(IllegalStateException.class, rc::increment);
        assertThat(ex.getMessage(), containsString("Too many recursive interceptor actions"));
    }

    /* ---------------------------------------------------------------------- */
    /* Helper methods to inspect the thread‑local RecursionCount               */
    /* ---------------------------------------------------------------------- */

    /**
     * Resets the thread‑local {@code RecursionCount} to a fresh instance.
     */
    private void resetRecursionCount() throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        // Force a new RecursionCount for the current thread
        rcHolder.remove();
    }

    /**
     * Returns the current {@code count} field of the thread‑local {@code RecursionCount}.
     */
    private int getRecursionCount() throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        Object rc = rcHolder.get(); // instance of RecursionCount
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        return (int) countField.get(rc);
    }
}
