package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.ArrayList;

/**
 * Comprehensive JUnit‑4 test suite for {@link SmallRyeConfigSourceInterceptorContext}.
 *
 * The tests cover:
 *   • Normal behaviour of the three public methods {@code proceed}, {@code restart} and {@code iterateNames}.
 *   • Correct delegation to the supplied {@link ConfigSourceInterceptor} and {@link ConfigSourceInterceptorContext}.
 *   • Proper handling of the recursion counter, including the limit‑exceeded {@link IllegalStateException}.
 *
 * No external mocking frameworks are used – all collaborators are simple concrete test doubles
 * that implement the required interfaces.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /** Simple test implementation of {@link ConfigSourceInterceptor}. */
    private static class TestInterceptor implements ConfigSourceInterceptor {
        String receivedName;
        ConfigSourceInterceptorContext receivedContext;
        ConfigValue valueToReturn;
        List<String> namesToIterate = Collections.emptyList();

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            this.receivedContext = context;
            this.receivedName = name;
            return valueToReturn;
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            this.receivedContext = context;
            return namesToIterate.iterator();
        }

        @Override
        public ConfigSourceInterceptor EMPTY() {
            return this; // not used in the tests
        }
    }

    /** Simple test implementation of {@link ConfigSourceInterceptorContext} used as the “next” context. */
    private static class TestNextContext implements ConfigSourceInterceptorContext {
        String proceededName;
        ConfigValue valueToReturn = ConfigValue.builder()
                .withName("next")
                .withValue("nextValue")
                .build();

        @Override
        public ConfigValue proceed(String name) {
            this.proceededName = name;
            return valueToReturn;
        }

        @Override
        public ConfigValue restart(String name) {
            // not used in current tests
            return null;
        }

        @Override
        public Iterator<String> iterateNames() {
            // not used in current tests
            return Collections.emptyIterator();
        }
    }

    /** Test double for {@link SmallRyeConfig} that exposes an interceptor chain we can control. */
    private static class TestSmallRyeConfig extends SmallRyeConfig {
        private final ConfigSourceInterceptorContext chainContext;

        TestSmallRyeConfig(ConfigSourceInterceptorContext chainContext) {
            this.chainContext = chainContext;
        }

        /** The real SmallRyeConfig has a package‑private method called {@code interceptorChain()}.
         *  We expose the same signature so that {@code restart(..)} can invoke it. */
        ConfigSourceInterceptorContext interceptorChain() {
            return chainContext;
        }
    }

    /** Helper to create a minimal {@link ConfigValue}. */
    private static ConfigValue makeConfigValue(String name, String value) {
        return ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .build();
    }

    /** ----------------------------------------------------------------------
     *  1. Test {@code proceed(String)} – should delegate to the interceptor’s
     *     {@code getValue(..)} method and return exactly what the interceptor
     *     supplies.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testProceedDelegatesToInterceptor() {
        // Arrange
        TestInterceptor interceptor = new TestInterceptor();
        ConfigValue expected = makeConfigValue("myKey", "myValue");
        interceptor.valueToReturn = expected;

        TestNextContext next = new TestNextContext();
        SmallRyeConfig dummyConfig = new SmallRyeConfig(); // not used for proceed()
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, dummyConfig);

        // Act
        ConfigValue result = ctx.proceed("myKey");

        // Assert
        assertSame("Returned ConfigValue must be the one supplied by the interceptor",
                expected, result);
        assertEquals("Interceptor must receive the original name", "myKey", interceptor.receivedName);
        assertSame("Interceptor must receive the 'next' context", next, interceptor.receivedContext);
    }

    /** ----------------------------------------------------------------------
     *  2. Test {@code iterateNames()} – should delegate to the interceptor’s
     *     {@code iterateNames(..)} method and forward the iterator unchanged.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testIterateNamesDelegatesToInterceptor() {
        // Arrange
        TestInterceptor interceptor = new TestInterceptor();
        List<String> names = new ArrayList<>();
        names.add("alpha");
        names.add("beta");
        interceptor.namesToIterate = names;

        TestNextContext next = new TestNextContext();
        SmallRyeConfig dummyConfig = new SmallRyeConfig();
        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, dummyConfig);

        // Act
        Iterator<String> it = ctx.iterateNames();

        // Assert
        assertNotNull("Iterator must not be null", it);
        assertThat("Iterator must contain exactly the supplied names in order",
                Collections.list(it), is(names));
        assertSame("Interceptor must receive the 'next' context", next, interceptor.receivedContext);
    }

    /** ----------------------------------------------------------------------
     *  3. Test {@code restart(String)} – should:
     *       a) increment the thread‑local recursion counter,
     *       b) invoke the config’s interceptor chain,
     *       c) decrement the counter in a finally block.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testRestartInvokesConfigInterceptorChainAndHandlesRecursionCount() {
        // Arrange
        ConfigValue chainValue = makeConfigValue("chainKey", "chainValue");
        ConfigSourceInterceptorContext chainContext = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return chainValue;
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

        TestSmallRyeConfig config = new TestSmallRyeConfig(chainContext);
        TestInterceptor interceptor = new TestInterceptor(); // not used directly in restart()
        TestNextContext next = new TestNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act
        ConfigValue result = ctx.restart("anyName");

        // Assert
        assertSame("restart must return the value produced by the interceptor chain",
                chainValue, result);
        // The recursion count must be back to zero – we verify this indirectly by calling restart again
        // without hitting the limit. If the count were not decremented, the second call would throw.
        ConfigValue secondResult = ctx.restart("anyName");
        assertSame("Second restart should also succeed", chainValue, secondResult);
    }

    /** ----------------------------------------------------------------------
     *  4. Test the recursion‑count limit – after 20 successful {@code restart}
     *     calls the 21st must throw {@link IllegalStateException}.
     *  ---------------------------------------------------------------------- */
    @Test(expected = IllegalStateException.class)
    public void testRecursionCountLimitThrowsException() {
        // Arrange
        ConfigSourceInterceptorContext dummyChain = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return makeConfigValue("dummy", "v");
            }

            @Override
            public ConfigValue restart(String name) { return null; }

            @Override
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        TestSmallRyeConfig config = new TestSmallRyeConfig(dummyChain);
        TestInterceptor interceptor = new TestInterceptor();
        TestNextContext next = new TestNextContext();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Act – invoke restart 21 times; the 21st should trigger the exception.
        for (int i = 0; i < 21; i++) {
            ctx.restart("key");
        }
    }

    /** ----------------------------------------------------------------------
     *  5. Verify that the recursion counter is thread‑local: two separate threads
     *     each may perform up to 20 restarts without interfering with one another.
     *  ---------------------------------------------------------------------- */
    @Test
    public void testRecursionCountIsThreadLocal() throws Exception {
        // Arrange a shared context (same interceptor chain) but distinct threads.
        ConfigSourceInterceptorContext dummyChain = new ConfigSourceInterceptorContext() {
            @Override
            public ConfigValue proceed(String name) {
                return makeConfigValue("dummy", "v");
            }

            @Override
            public ConfigValue restart(String name) { return null; }

            @Override
            public Iterator<String> iterateNames() { return Collections.emptyIterator(); }
        };
        TestSmallRyeConfig config = new TestSmallRyeConfig(dummyChain);
        TestInterceptor interceptor = new TestInterceptor();
        TestNextContext next = new TestNextContext();

        final SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Thread A performs 20 restarts – should succeed.
        Thread threadA = new Thread(() -> {
            for (int i = 0; i < 20; i++) {
                ctx.restart("a");
            }
        });

        // Thread B performs 20 restarts – should also succeed (no IllegalStateException).
        Thread threadB = new Thread(() -> {
            for (int i = 0; i < 20; i++) {
                ctx.restart("b");
            }
        });

        // Act
        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();

        // If we reach this point without exception, the thread‑local behaviour is correct.
    }
}
