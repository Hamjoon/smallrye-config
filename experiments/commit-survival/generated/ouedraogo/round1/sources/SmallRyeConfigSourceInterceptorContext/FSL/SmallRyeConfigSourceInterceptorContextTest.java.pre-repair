package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Iterator;
import java.util.List;
import java.util.Arrays;

/**
 * Unit tests for {@link SmallRyeConfigSourceInterceptorContext}.
 * The tests cover:
 * <ul>
 *   <li>delegation of {@code proceed} to the configured {@link ConfigSourceInterceptor}</li>
 *   <li>delegation of {@code iterateNames} to the interceptor</li>
 *   <li>the {@code restart} method invoking the configuration’s interceptor chain</li>
 *   <li>the recursion‑count guard in {@link SmallRyeConfigSourceInterceptorContext.RecursionCount}</li>
 * </ul>
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    // ----------------------------------------------------------------------
    // Helper implementations
    // ----------------------------------------------------------------------

    /** Simple {@link ConfigValue} factory used in the tests. */
    private static ConfigValue configValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** Minimal {@link ConfigSourceInterceptor} that returns a preset {@link ConfigValue}
     *  and a preset iterator for {@code iterateNames}. */
    private static class TestInterceptor implements ConfigSourceInterceptor {
        private final ConfigValue toReturn;
        private final List<String> names;

        TestInterceptor(ConfigValue toReturn, List<String> names) {
            this.toReturn = toReturn;
            this.names = names;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // ignore the supplied context – just return the preset value
            return toReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return names.iterator();
        }

        @Override
        public ConfigSourceInterceptor EMPTY() {
            throw new UnsupportedOperationException("Not needed for the test");
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} used as the “next” element in the chain. */
    private static class DummyNextContext implements ConfigSourceInterceptorContext {
        @Override public ConfigValue proceed(String name) { return null; }
        @Override public ConfigValue restart(String name) { return null; }
        @Override public Iterator<String> iterateNames() { return Arrays.<String>asList().iterator(); }
    }

    /** Minimal {@link SmallRyeConfig} that returns a controllable interceptor chain. */
    private static class TestConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        /** The real SmallRyeConfig has a method called {@code interceptorChain()} that returns a
         *  {@link ConfigSourceInterceptorContext}.  We provide a simple implementation that
         *  returns the context supplied to the constructor. */
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }

        // All other methods of SmallRyeConfig are irrelevant for the tests and therefore
        // inherit the default (unimplemented) behaviour.
    }

    /** Simple {@link ConfigSourceInterceptorContext} that returns a predefined {@link ConfigValue}
     *  when {@code proceed} is called. */
    private static class SimpleChainContext implements ConfigSourceInterceptorContext {
        private final ConfigValue value;

        SimpleChainContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue proceed(String name) {
            // ignore the requested name – always return the preset value
            return value;
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in the test
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Arrays.<String>asList().iterator();
        }
    }

    // ----------------------------------------------------------------------
    // Tests
    // ----------------------------------------------------------------------

    @Test
    public void testProceedDelegatesToInterceptor() {
        ConfigValue expected = configValue("my.prop", "myValue");
        TestInterceptor interceptor = new TestInterceptor(expected, Arrays.asList("a", "b"));
        DummyNextContext next = new DummyNextContext();
        SmallRyeConfig dummyConfig = new SmallRyeConfig() {
            // No need to override anything for this test
        };

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, dummyConfig);

        ConfigValue result = ctx.proceed("my.prop");
        assertSame("The value returned by proceed should be exactly the one supplied by the interceptor",
                expected, result);
    }

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        List<String> expectedNames = Arrays.asList("first", "second", "third");
        TestInterceptor interceptor = new TestInterceptor(null, expectedNames);
        DummyNextContext next = new DummyNextContext();
        SmallRyeConfig dummyConfig = new SmallRyeConfig() {};

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, dummyConfig);

        Iterator<String> iterator = ctx.iterateNames();
        assertNotNull("Iterator must not be null", iterator);
        assertTrue("Iterator should have elements", iterator.hasNext());
        assertEquals("First element must match", "first", iterator.next());
        assertEquals("Second element must match", "second", iterator.next());
        assertEquals("Third element must match", "third", iterator.next());
        assertFalse("No more elements expected", iterator.hasNext());
    }

    @Test
    public void testRestartInvokesInterceptorChain() {
        // The value that the interceptor chain will return
        ConfigValue chainValue = configValue("restarted.prop", "restartedValue");

        // Context that will be returned by config.interceptorChain()
        SimpleChainContext chainContext = new SimpleChainContext(chainValue);

        // Config that returns the above chainContext
        TestConfig config = new TestConfig(chainContext);

        // Interceptor and next context are irrelevant for restart – they can be dummies
        TestInterceptor interceptor = new TestInterceptor(null, Arrays.asList());
        DummyNextContext next = new DummyNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        ConfigValue result = ctx.restart("any.name");
        assertSame("restart should return the value produced by the interceptor chain",
                chainValue, result);
    }

    @Test
    public void testRecursionCountStopsAfterTwentyCalls() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc =
                new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment 20 times – should be fine
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }

        // The 21st increment must throw IllegalStateException
        try {
            rc.increment();
            fail("Expected IllegalStateException after 21st increment");
        } catch (IllegalStateException e) {
            assertEquals("Too many recursive interceptor actions", e.getMessage());
        }

        // After the exception the internal count should still be 20 (the increment that threw
        // does not change the state). Decrement back to zero to verify decrement works.
        for (int i = 0; i < 20; i++) {
            rc.decrement();
        }
        assertEquals("After decrementing 20 times the count should be zero", 0, rc.count);
    }
}
