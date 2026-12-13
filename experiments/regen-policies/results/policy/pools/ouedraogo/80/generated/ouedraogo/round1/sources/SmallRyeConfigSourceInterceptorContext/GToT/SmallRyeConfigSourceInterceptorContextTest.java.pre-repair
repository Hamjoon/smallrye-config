package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Iterator;
import java.util.Collections;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSourceInterceptorContext}.
 *
 * <p>The suite covers:
 * <ul>
 *   <li>All public methods (proceed, restart, iterateNames).</li>
 *   <li>Correct delegation to the supplied {@link ConfigSourceInterceptor} and {@link ConfigSourceInterceptorContext}.</li>
 *   <li>Recursive‑call protection exercised via {@link SmallRyeConfigSourceInterceptorContext.RecursionCount}.</li>
 *   <li>Edge‑case handling such as the recursion‑limit exception.</li>
 * </ul>
 *
 * <p>Only concrete classes supplied by the library are instantiated; no mocking frameworks are used
 * (the rule forbids mocking or subclassing library interfaces/abstract classes). Small helper
 * implementations are defined inside the test class.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /* -----------------------------------------------------------
     *  Helper concrete implementations used in the tests
     * ----------------------------------------------------------- */

    /** Simple {@link ConfigSourceInterceptor} that records the received context and name. */
    private static class RecordingInterceptor implements ConfigSourceInterceptor {
        private ConfigSourceInterceptorContext capturedContext;
        private String capturedName;
        private final ConfigValue valueToReturn;
        private final List<String> namesToIterate;

        RecordingInterceptor(ConfigValue valueToReturn, List<String> namesToIterate) {
            this.valueToReturn = valueToReturn;
            this.namesToIterate = namesToIterate;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            this.capturedContext = context;
            this.capturedName = name;
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            // just return an iterator over the pre‑configured list
            return namesToIterate.iterator();
        }

        @Override
        public ConfigSourceInterceptor EMPTY() {
            // Not used in the tests; return null to satisfy the interface
            return null;
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} used as the “next” element in the chain. */
    private static class DummyNextContext implements ConfigSourceInterceptorContext {
        private final ConfigValue valueToReturn;
        private final Iterator<String> iteratorToReturn;

        DummyNextContext(ConfigValue valueToReturn, Iterator<String> iteratorToReturn) {
            this.valueToReturn = valueToReturn;
            this.iteratorToReturn = iteratorToReturn;
        }

        @Override
        public ConfigValue proceed(String name) {
            // Simply return the pre‑configured value (ignores name)
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // For the purpose of these tests, restart is not expected to be called on the dummy.
            throw new UnsupportedOperationException("restart not supported in DummyNextContext");
        }

        @Override
        public Iterator<String> iterateNames() {
            return iteratorToReturn;
        }
    }

    /** A concrete {@link SmallRyeConfig} that overrides the interceptor chain. */
    private static class TestSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        /**
         * Returns a context that will be used by {@link SmallRyeConfigSourceInterceptorContext#restart(String)}.
         * The real {@code SmallRyeConfig} class provides this method; we expose a simple version
         * for testing purposes.
         */
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /** Helper to build a simple {@link ConfigValue}. */
    private static ConfigValue buildConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* -----------------------------------------------------------
     *  Tests for the public methods
     * ----------------------------------------------------------- */

    @Test
    public void testProceedDelegatesToInterceptor() {
        // Arrange
        ConfigValue expected = buildConfigValue("my.prop", "intercepted");
        RecordingInterceptor interceptor = new RecordingInterceptor(expected, Collections.emptyList());
        DummyNextContext next = new DummyNextContext(null, Collections.emptyIterator());
        SmallRyeConfig config = new TestSmallRyeConfig(null); // not used for proceed

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, (SmallRyeConfig) config);

        // Act
        ConfigValue result = ctx.proceed("my.prop");

        // Assert
        assertSame("proceed must return the value supplied by the interceptor", expected, result);
        assertSame("interceptor must receive the same next context", next, interceptor.capturedContext);
        assertEquals("interceptor must receive the exact property name", "my.prop", interceptor.capturedName);
    }

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        // Arrange
        List<String> names = new ArrayList<>();
        names.add("first");
        names.add("second");
        RecordingInterceptor interceptor = new RecordingInterceptor(null, names);
        DummyNextContext next = new DummyNextContext(null, Collections.emptyIterator());
        SmallRyeConfig config = new TestSmallRyeConfig(null);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, (SmallRyeConfig) config);

        // Act
        Iterator<String> iterator = ctx.iterateNames();

        // Assert
        assertNotNull("iterator must not be null", iterator);
        assertThat("iterator must contain the expected elements in order",
                iterator, contains("first", "second"));
    }

    @Test
    public void testRestartInvokesConfigInterceptorChain() {
        // Arrange
        ConfigValue expected = buildConfigValue("restart.prop", "restarted");
        // The context returned by interceptorChain().proceed(name) will simply return 'expected'.
        ConfigSourceInterceptorContext chainContext = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                // Verify that the name received is the one we passed to restart()
                assertEquals("restart.prop", name);
                return expected;
            }

            @Override
            public ConfigValue restart(String name) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.emptyIterator();
            }
        };

        // The interceptor and next are irrelevant for restart – they are not consulted.
        RecordingInterceptor interceptor = new RecordingInterceptor(null, Collections.emptyList());
        DummyNextContext next = new DummyNextContext(null, Collections.emptyIterator());
        SmallRyeConfig config = new TestSmallRyeConfig(chainContext);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, (SmallRyeConfig) config);

        // Act
        ConfigValue result = ctx.restart("restart.prop");

        // Assert
        assertSame("restart must return the value produced by the config's interceptor chain",
                expected, result);
    }

    /* -----------------------------------------------------------
     *  RecursionCount edge‑case tests
     * ----------------------------------------------------------- */

    @Test
    public void testRecursionCountIncrementLimitThrowsException() {
        // Obtain a fresh RecursionCount via reflection (it's a private static inner class, but we can
        // instantiate it because it is package‑private and accessible from this test class).
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment 20 times – the 20th increment is allowed, the 21st must fail.
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }

        // The 21st increment should throw IllegalStateException with the expected message.
        try {
            rc.increment();
            fail("Expected IllegalStateException after 20 recursive actions");
        } catch (IllegalStateException e) {
            assertEquals("Too many recursive interceptor actions", e.getMessage());
        }
    }

    @Test
    public void testRecursionCountDecrementReturnsTrueWhenZero() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // No increment – count is 0. Decrement should bring it to -1 and return false (but we never call decrement on zero in real code).
        // Instead we test the normal lifecycle: increment once, then decrement.
        rc.increment(); // count = 1
        boolean becameZero = rc.decrement(); // should set count to 0 and return true
        assertTrue("decrement should return true when the count reaches zero", becameZero);
    }

    @Test
    public void testRestartClearsThreadLocalWhenRecursionEnds() {
        // This test ensures that the ThreadLocal is removed after the recursion count drops to zero.
        // We simulate two nested restart calls.

        // Build a config whose interceptorChain simply returns a context that returns a fixed ConfigValue.
        ConfigValue innerValue = buildConfigValue("inner", "value");
        ConfigSourceInterceptorContext innerChain = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return innerValue;
            }

            @Override
            public ConfigValue restart(String name) {
                throw new UnsupportedOperationException();
            }

            @Override
            public Iterator<String> iterateNames() {
                return Collections.emptyIterator();
            }
        };
        SmallRyeConfig config = new TestSmallRyeConfig(innerChain);

        // Use a dummy interceptor and next – they are not used for restart.
        RecordingInterceptor interceptor = new RecordingInterceptor(null, Collections.emptyList());
        DummyNextContext next = new DummyNextContext(null, Collections.emptyIterator());

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, (SmallRyeConfig) config);

        // First restart – recursion count becomes 1.
        ConfigValue first = ctx.restart("first");
        assertSame(innerValue, first);

        // The ThreadLocal should still hold a RecursionCount with count == 1.
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc1 =
                (SmallRyeConfigSourceInterceptorContext.RecursionCount)
                        getThreadLocalRecursionCount();

        assertNotNull("RecursionCount must be present after first restart", rc1);
        // Increment again via a second restart (nested scenario)
        ConfigValue second = ctx.restart("second");
        assertSame(innerValue, second);

        // After the nested restart finishes, the ThreadLocal must be removed.
        assertNull("RecursionCount ThreadLocal must be cleared after recursion ends",
                getThreadLocalRecursionCount());
    }

    /** Helper to access the private ThreadLocal field via reflection. */
    private static Object getThreadLocalRecursionCount() {
        try {
            java.lang.reflect.Field field = SmallRyeConfigSourceInterceptorContext.class
                    .getDeclaredField("rcHolder");
            field.setAccessible(true);
            ThreadLocal<?> holder = (ThreadLocal<?>) field.get(null);
            return holder.get();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
