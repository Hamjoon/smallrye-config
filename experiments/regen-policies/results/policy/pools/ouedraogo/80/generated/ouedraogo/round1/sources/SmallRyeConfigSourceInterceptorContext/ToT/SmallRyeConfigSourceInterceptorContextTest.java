package io.smallrye.config;
import io.smallrye.config.SmallRyeConfigSourceInterceptorContext.RecursionCount;


import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.Iterator;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSourceInterceptorContext}.
 * The tests cover:
 * <ul>
 *   <li>delegation of {@code proceed}</li>
 *   <li>delegation of {@code iterateNames}</li>
 *   <li>behaviour of {@code restart}, including recursion‑count handling</li>
 *   <li>the {@link SmallRyeConfigSourceInterceptorContext.RecursionCount} logic
 *       (increment, overflow, decrement)</li>
 * </ul>
 * No external mocking frameworks are used; real stub implementations are created
 * for the library interfaces, as required by the task description.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /* ------------------------------------------------------------
     *  Simple stub implementations of the library interfaces
     * ------------------------------------------------------------ */

    /** Minimal {@link ConfigSourceInterceptor} that records the arguments it receives. */
    private static class StubInterceptor implements ConfigSourceInterceptor {
        ConfigValue valueToReturn;
        ConfigSourceInterceptorContext capturedContext;
        String capturedName;

        StubInterceptor(ConfigValue valueToReturn) {
            this.valueToReturn = valueToReturn;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            this.capturedContext = context;
            this.capturedName = name;
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            // Return a deterministic iterator for testing
            return Collections.singletonList("stub-name").iterator();
        }

        // The EMPTY default method is not required for the tests.
    }

    /** Minimal {@link ConfigSourceInterceptorContext} that simply returns a preset {@link ConfigValue}. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final ConfigValue value;

        SimpleContext(ConfigValue value) {
            this.value = value;
        }

        @Override
        public ConfigValue proceed(String name) {
            return value;
        }

        @Override
        public ConfigValue restart(String name) {
            return value;
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /** Stub {@link SmallRyeConfig} that supplies a controllable interceptor chain. */
    private static class StubSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        StubSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        /**
         * The real {@code SmallRyeConfig} class provides an {@code interceptorChain()} method.
         * We expose it here so that {@code SmallRyeConfigSourceInterceptorContext.restart()}
         * can delegate to the supplied {@code chainContext}.
         */
        @Override
        public ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }

        // All other methods of {@code SmallRyeConfig} are irrelevant for the tests
        // and therefore inherit the default (no‑op) behaviour.
    }

    /* ------------------------------------------------------------
     *  Helper to build a simple {@link ConfigValue}
     * ------------------------------------------------------------ */
    private static ConfigValue buildConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /* ------------------------------------------------------------
     *  Tests for the public methods of SmallRyeConfigSourceInterceptorContext
     * ------------------------------------------------------------ */

    @Test
    public void proceed_delegatesToInterceptor_andReturnsItsValue() {
        // Arrange
        ConfigValue expected = buildConfigValue("my.key", "myValue");
        StubInterceptor interceptor = new StubInterceptor(expected);
        ConfigSourceInterceptorContext next = new SimpleContext(buildConfigValue("next.key", "nextValue"));
        SmallRyeConfig config = new StubSmallRyeConfig(null); // config is not used for proceed

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        ConfigValue actual = ctx.proceed("my.key");

        // Assert
        assertSame("proceed should return the value supplied by the interceptor", expected, actual);
        assertSame("interceptor should receive the 'next' context as argument", next, interceptor.capturedContext);
        assertEquals("interceptor should receive the exact name passed to proceed()", "my.key", interceptor.capturedName);
    }

    @Test
    public void iterateNames_delegatesToInterceptor_andReturnsItsIterator() {
        // Arrange
        StubInterceptor interceptor = new StubInterceptor(null);
        ConfigSourceInterceptorContext next = new SimpleContext(null);
        SmallRyeConfig config = new StubSmallRyeConfig(null);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        Iterator<String> iterator = ctx.iterateNames();

        // Assert
        assertNotNull("iterateNames must not return null", iterator);
        assertTrue("iterator should contain the single stub element", iterator.hasNext());
        assertEquals("iterator element must match the stub value", "stub-name", iterator.next());
        assertFalse("iterator should be exhausted after one element", iterator.hasNext());
    }

    @Test
    public void restart_callsConfigInterceptorChain_andManagesRecursionCount() throws Exception {
        // Arrange
        ConfigValue chainResult = buildConfigValue("restarted.key", "restartedValue");
        SimpleContext chainContext = new SimpleContext(chainResult);
        StubSmallRyeConfig config = new StubSmallRyeConfig(chainContext);

        // A dummy interceptor – its behaviour is irrelevant for restart()
        StubInterceptor dummyInterceptor = new StubInterceptor(null);
        ConfigSourceInterceptorContext dummyNext = new SimpleContext(null);

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(dummyInterceptor, dummyNext, config);

        // Ensure the ThreadLocal is clean before the test
        clearRecursionCountThreadLocal();

        // Act
        ConfigValue result = ctx.restart("any.name");

        // Assert result
        assertSame("restart must return the value produced by the config's interceptor chain", chainResult, result);

        // Assert recursion‑count handling via reflection
        RecursionCount rc = getCurrentRecursionCount();
        assertEquals("After a successful restart the recursion count must be back to zero", 0, rc.count);
        // The ThreadLocal should have been removed; a subsequent get() creates a fresh instance.
        // Verify that the holder no longer contains the previous RecursionCount instance.
        Field holderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        holderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<RecursionCount> holder = (ThreadLocal<RecursionCount>) holderField.get(null);
        assertNotSame("ThreadLocal should have been cleared, yielding a new RecursionCount instance on next get()", rc, holder.get());
    }

    /* ------------------------------------------------------------
     *  Tests for the internal RecursionCount helper class
     * ------------------------------------------------------------ */

    @Test
    public void recursionCount_incrementUpToLimitSucceeds() {
        RecursionCount rc = new RecursionCount();
        // Increment 20 times – the limit is exclusive (20 is allowed)
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }
        assertEquals("After 20 increments the internal count must be 20", 20, rc.count);
        // No exception should have been thrown.
    }

    @Test(expected = IllegalStateException.class)
    public void recursionCount_incrementBeyondLimitThrows() {
        RecursionCount rc = new RecursionCount();
        // Reach the limit
        for (int i = 0; i < 20; i++) {
            rc.increment();
        }
        // The 21st increment must fail
        rc.increment();
    }

    @Test
    public void recursionCount_decrementReturnsTrueWhenZero() {
        RecursionCount rc = new RecursionCount();
        rc.increment(); // count = 1
        rc.increment(); // count = 2

        assertFalse("decrement should return false when count does not reach zero", rc.decrement()); // count = 1
        assertTrue("decrement should return true when count becomes zero", rc.decrement()); // count = 0
        assertEquals("After decrementing to zero, internal count must be 0", 0, rc.count);
    }

    /* ------------------------------------------------------------
     *  Utility methods for accessing the private ThreadLocal<RecursionCount>
     * ------------------------------------------------------------ */

    /** Clears the ThreadLocal that holds the current {@link RecursionCount}. */
    private static void clearRecursionCountThreadLocal() throws Exception {
        Field holderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        holderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<RecursionCount> holder = (ThreadLocal<RecursionCount>) holderField.get(null);
        holder.remove();
    }

    /** Retrieves the {@link RecursionCount} instance currently associated with the thread. */
    private static RecursionCount getCurrentRecursionCount() throws Exception {
        Field holderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        holderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<RecursionCount> holder = (ThreadLocal<RecursionCount>) holderField.get(null);
        return holder.get();
    }
}
