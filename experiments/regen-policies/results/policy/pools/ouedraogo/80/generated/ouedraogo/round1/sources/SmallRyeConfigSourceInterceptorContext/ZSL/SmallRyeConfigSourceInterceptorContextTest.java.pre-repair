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
 * Tests for {@link SmallRyeConfigSourceInterceptorContext}.
 */
public class SmallRyeConfigSourceInterceptorContextTest {

    /** Simple {@link ConfigSourceInterceptor} that returns a predictable {@link ConfigValue}. */
    private static class TestInterceptor implements ConfigSourceInterceptor {
        private final List<String> namesToIterate;

        TestInterceptor(List<String> namesToIterate) {
            this.namesToIterate = namesToIterate;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // Return a ConfigValue that contains the name and a simple value.
            return ConfigValue.builder()
                    .withName(name)
                    .withValue("intercepted-" + name)
                    .build();
        }

        @Override
        public Iterator<String> iterateNames(ConfigSourceInterceptorContext context) {
            return namesToIterate.iterator();
        }
    }

    /** Dummy {@link ConfigSourceInterceptorContext} used as the “next” element in the chain. */
    private static class DummyNextContext implements ConfigSourceInterceptorContext {
        @Override
        public ConfigValue proceed(String name) {
            // Should never be called by the interceptor in our tests, but return a safe value.
            return ConfigValue.builder()
                    .withName(name)
                    .withValue("dummy-" + name)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            throw new UnsupportedOperationException("restart not supported in DummyNextContext");
        }

        @Override
        public Iterator<String> iterateNames() {
            return Collections.emptyIterator();
        }
    }

    /**
     * Minimal concrete subclass of {@link SmallRyeConfig} that supplies an {@code interceptorChain()}
     * returning a simple {@link ConfigSourceInterceptorContext}. The real {@code SmallRyeConfig}
     * constructor is not visible, so we create a subclass with a public no‑arg constructor.
     */
    private static class TestConfig extends SmallRyeConfig {
        // The real library provides many constructors; we rely on the default no‑arg one.
        public TestConfig() {
            super();
        }

        /**
         * Mimics the internal interceptor chain used by {@code restart}. Returns a context whose
         * {@code proceed} method yields a ConfigValue that indicates it came from the restart path.
         */
        public ConfigSourceInterceptorContext interceptorChain() {
            return new ConfigSourceInterceptorContext() {
                @Override
                public ConfigValue proceed(String name) {
                    return ConfigValue.builder()
                            .withName(name)
                            .withValue("restarted-" + name)
                            .build();
                }

                @Override
                public ConfigValue restart(String name) {
                    // Not needed for the test.
                    throw new UnsupportedOperationException();
                }

                @Override
                public Iterator<String> iterateNames() {
                    return Collections.emptyIterator();
                }
            };
        }
    }

    @Test
    public void testProceedDelegatesToInterceptor() {
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyList());
        DummyNextContext next = new DummyNextContext();
        TestConfig config = new TestConfig();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        ConfigValue result = ctx.proceed("myKey");
        assertNotNull(result);
        assertEquals("myKey", result.getName());
        assertEquals("intercepted-myKey", result.getValue());
    }

    @Test
    public void testIterateNamesReturnsInterceptorIterator() {
        List<String> expected = new ArrayList<>();
        expected.add("alpha");
        expected.add("beta");
        expected.add("gamma");

        TestInterceptor interceptor = new TestInterceptor(expected);
        DummyNextContext next = new DummyNextContext();
        TestConfig config = new TestConfig();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        Iterator<String> it = ctx.iterateNames();
        List<String> actual = new ArrayList<>();
        while (it.hasNext()) {
            actual.add(it.next());
        }

        assertThat(actual, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testRestartCallsInterceptorChainAndManagesRecursionCount() throws Exception {
        TestInterceptor interceptor = new TestInterceptor(Collections.emptyList());
        DummyNextContext next = new DummyNextContext();
        TestConfig config = new TestConfig();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // Capture the RecursionCount instance before the call.
        Object rcBefore = getRecursionCountInstance();

        ConfigValue restarted = ctx.restart("restartKey");
        assertNotNull(restarted);
        assertEquals("restartKey", restarted.getName());
        assertEquals("restarted-restartKey", restarted.getValue());

        // After the call the ThreadLocal should have been cleared (a new instance is created).
        Object rcAfter = getRecursionCountInstance();
        assertNotSame("RecursionCount instance should be cleared after successful restart", rcBefore, rcAfter);
    }

    @Test(expected = IllegalStateException.class)
    public void testRecursionCountOverflowThrowsException() throws Exception {
        // Prepare a RecursionCount with count == 20 to trigger the overflow check.
        Object rc = new SmallRyeConfigSourceInterceptorContext.RecursionCount();
        setRecursionCountValue(rc, 20);
        setThreadLocalRecursionCount(rc);

        TestInterceptor interceptor = new TestInterceptor(Collections.emptyList());
        DummyNextContext next = new DummyNextContext();
        TestConfig config = new TestConfig();

        SmallRyeConfigSourceInterceptorContext ctx =
                new SmallRyeConfigSourceInterceptorContext(interceptor, next, config);

        // This call should hit the overflow condition and throw IllegalStateException.
        ctx.restart("anyKey");
    }

    /** Helper that retrieves the current RecursionCount instance from the private ThreadLocal. */
    private Object getRecursionCountInstance() throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<?> rcHolder = (ThreadLocal<?>) rcHolderField.get(null);
        return rcHolder.get();
    }

    /** Helper that sets the internal count field of a RecursionCount instance. */
    private void setRecursionCountValue(Object rc, int value) throws Exception {
        Field countField = rc.getClass().getDeclaredField("count");
        countField.setAccessible(true);
        countField.setInt(rc, value);
    }

    /** Helper that installs a given RecursionCount into the private ThreadLocal. */
    private void setThreadLocalRecursionCount(Object rc) throws Exception {
        Field rcHolderField = SmallRyeConfigSourceInterceptorContext.class.getDeclaredField("rcHolder");
        rcHolderField.setAccessible(true);
        @SuppressWarnings("unchecked")
        ThreadLocal<Object> rcHolder = (ThreadLocal<Object>) rcHolderField.get(null);
        rcHolder.set(rc);
    }
}
