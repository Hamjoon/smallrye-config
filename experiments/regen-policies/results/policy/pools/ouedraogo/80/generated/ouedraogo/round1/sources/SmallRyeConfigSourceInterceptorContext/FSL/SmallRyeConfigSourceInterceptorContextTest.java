package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigValue;
import org.junit.Test;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SmallRyeConfigSourceInterceptorContextTest {

    /** Simple {@link ConfigValue} used in the tests. */
    private static ConfigValue sampleConfigValue() {
        // ConfigValue.builder() is the public factory method.
        return ConfigValue.builder()
                .withName("sample")
                .withValue("value")
                .build();
    }

    /** Minimal {@link ConfigSourceInterceptor} implementation that records the arguments it receives. */
    private static final class RecordingInterceptor implements ConfigSourceInterceptor {
        final AtomicReference<String> receivedName = new AtomicReference<>();
        final AtomicReference<ConfigSourceInterceptorContext> receivedContext = new AtomicReference<>();
        final ConfigValue valueToReturn;

        RecordingInterceptor(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            receivedContext.set(context);
            receivedName.set(name);
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            // Return a simple iterator over a fixed list.
            return List.of("one", "two", "three").iterator();
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} used as the “next” element of the chain. */
    private static final class DummyNextContext implements ConfigSourceInterceptorContext {
        @Override
        public ConfigValue proceed(String name) {
            // Not used in the current tests.
            return null;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in the current tests.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not used in the current tests.
            return Collections.emptyIterator();
        }
    }

    /** A small subclass of {@link SmallRyeConfig} that provides a controllable interceptor chain. */
    private static final class TestSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        /**
         * The real SmallRyeConfig class has a method called {@code interceptorChain()} that returns a
         * {@link ConfigSourceInterceptorContext}.  We expose a public method with the same signature so that the
         * {@code restart} implementation can be exercised without touching any internal state.
         */
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /** A {@link ConfigSourceInterceptorContext} that simply returns a predefined {@link ConfigValue}. */
    private static final class FixedChainContext implements ConfigSourceInterceptorContext {
        private final ConfigValue fixedValue;

        FixedChainContext(ConfigValue fixedValue) {
            this.fixedValue = fixedValue;
        }

        @Override
        public ConfigValue proceed(String name) {
            // The name is not relevant for this test – we always return the same value.
            return fixedValue;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for the test.
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            // Not needed for the test.
            return Collections.emptyIterator();
        }
    }

    @Test
    public void testProceedDelegatesToInterceptor() {
        ConfigValue expected = sampleConfigValue();
        RecordingInterceptor interceptor = new RecordingInterceptor(expected);
        ConfigSourceInterceptorContext next = new DummyNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, new SmallRyeConfig());

        ConfigValue result = ctx.proceed("my.property");

        assertSame("proceed must return the value supplied by the interceptor", expected, result);
        assertEquals("interceptor must receive the same name", "my.property", interceptor.receivedName.get());
        assertSame("interceptor must receive the same context (the 'next' element)", next, interceptor.receivedContext.get());
    }

    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        RecordingInterceptor interceptor = new RecordingInterceptor(sampleConfigValue());
        ConfigSourceInterceptorContext next = new DummyNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, new SmallRyeConfig());

        Iterator<String> iterator = ctx.iterateNames();

        assertTrue("iterator should have elements", iterator.hasNext());
        assertEquals("first element must be 'one'", "one", iterator.next());
        assertEquals("second element must be 'two'", "two", iterator.next());
        assertEquals("third element must be 'three'", "three", iterator.next());
        assertFalse("no more elements expected", iterator.hasNext());
    }

    @Test
    public void testRestartCallsInterceptorChainAndHandlesRecursionCount() throws Exception {
        ConfigValue chainValue = sampleConfigValue();
        FixedChainContext chainContext = new FixedChainContext(chainValue);
        TestSmallRyeConfig config = new TestSmallRyeConfig(chainContext);

        // Use a dummy interceptor – its behaviour is irrelevant for restart().
        ConfigSourceInterceptor dummyInterceptor = new ConfigSourceInterceptor() {
            @Override
            public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
                return null;
            }
        };
        ConfigSourceInterceptorContext next = new DummyNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(dummyInterceptor, next, config);

        // Access the private ThreadLocal<RecursionCount> rcHolder via reflection.
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<SmallRyeConfigSourceInterceptorContext.RecursionCount> rcHolder =
                (ThreadLocal<SmallRyeConfigSourceInterceptorContext.RecursionCount>) rcHolderField.get(null);

        // Ensure the count starts at zero.
        SmallRyeConfigSourceInterceptorContext.RecursionCount rcBefore = rcHolder.get();
        Field countField = SmallRyeConfigSourceInterceptorContext.RecursionCount.class.getDeclaredField("count");
        countField.setAccessible(true);
        assertEquals("Recursion count must start at 0", 0, countField.getInt(rcBefore));

        // Call restart – it should increment, invoke the chain, then decrement and remove the ThreadLocal entry.
        ConfigValue result = ctx.restart("any.name");
        assertSame("restart must return the value produced by the interceptor chain", chainValue, result);

        // After the call the ThreadLocal must have been cleared – a new RecursionCount instance is created.
        SmallRyeConfigSourceInterceptorContext.RecursionCount rcAfter = rcHolder.get();
        assertEquals("Recursion count must be back to 0 after restart finishes", 0, countField.getInt(rcAfter));
        // The instance before and after should be different because the original was removed.
        assertNotSame("ThreadLocal entry should have been removed and recreated", rcBefore, rcAfter);
    }

    @Test
    public void testRecursionCountIncrementLimit() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment 20 times – this is allowed.
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }

        // The 21st increment must throw IllegalStateException.
        try {
            rc.increment();
            fail("Expected IllegalStateException after 21st increment");
        } catch (IllegalStateException e) {
            assertEquals("Too many recursive interceptor actions", e.getMessage());
        }
    }

    @Test
    public void testRecursionCountDecrementReturnsTrueWhenZero() {
        SmallRyeConfigSourceInterceptorContext.RecursionCount rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();

        // Increment a few times then decrement back to zero.
        rc.increment(); // count = 1
        rc.increment(); // count = 2

        // First decrement – count becomes 1, should return false.
        assertFalse("decrement should return false when count > 0", rc.decrement());

        // Second decrement – count becomes 0, should return true.
        assertTrue("decrement should return true when count reaches 0", rc.decrement());
    }
}
