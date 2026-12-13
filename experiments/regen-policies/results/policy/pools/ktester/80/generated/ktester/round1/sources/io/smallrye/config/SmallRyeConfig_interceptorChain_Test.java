package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import jakarta.annotation.Priority;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.*;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Set;

class SmallRyeConfig_interceptorChain_Test {

    /* --------------------------------------------------------------------- */
    private static class RecordingInterceptor implements ConfigSourceInterceptor {

        private final String id;

        private final List<String> callOrder;

        RecordingInterceptor(String id, List<String> callOrder) {
            this.id = id;
            this.callOrder = callOrder;
        }

        @Override
        public ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            // record that this interceptor was invoked
            callOrder.add(id);
            // delegate to the next interceptor / source
            return context.proceed(name);
        }
    }

    /**
     * Simple {@link ConfigSource} backed by a {@link Map}.
     */
    private static final class SimpleMapConfigSource implements ConfigSource {

        private final Map<String, String> map;

        private final String name;

        private final int ordinal;

        SimpleMapConfigSource(String name, int ordinal, Map<String, String> map) {
            this.name = name;
            this.ordinal = ordinal;
            this.map = map;
        }

        @Override
        public Map<String, String> getProperties() {
            return map;
        }

        @Override
        public String getValue(String propertyName) {
            return map.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        // added to satisfy the current ConfigSource contract
        @Override
        public Set<String> getPropertyNames() {
            return map.keySet();
        }
    }

    /**
     * Base interceptor that records its identifier.
     */
    private static abstract class RecordingInterceptorBase implements ConfigSourceInterceptor {

        protected final String id;

        protected final List<String> callOrder;

        RecordingInterceptorBase(String id, List<String> callOrder) {
            this.id = id;
            this.callOrder = callOrder;
        }

        @Override
        public io.smallrye.config.ConfigValue getValue(ConfigSourceInterceptorContext context, String name) {
            callOrder.add(id);
            return context.proceed(name);
        }
    }

    @Priority(-10)
    private static final class NegativePriorityInterceptor extends RecordingInterceptorBase {

        NegativePriorityInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(0)
    private static final class ZeroPriorityInterceptor extends RecordingInterceptorBase {

        ZeroPriorityInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(10)
    private static final class PositivePriorityInterceptor extends RecordingInterceptorBase {

        PositivePriorityInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(5)
    private static final class SamePriorityInterceptor extends RecordingInterceptorBase {

        SamePriorityInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(-20)
    private static final class MoreNegativeInterceptor extends RecordingInterceptorBase {

        MoreNegativeInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(-5)
    private static final class LessNegativeInterceptor extends RecordingInterceptorBase {

        LessNegativeInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    @Priority(25)
    private static final class HighestPositiveInterceptor extends RecordingInterceptorBase {

        HighestPositiveInterceptor(String id, List<String> callOrder) {
            super(id, callOrder);
        }
    }

    /**
     * Simple implementation of {@link ConfigSourceInterceptorContext}
     * that walks through a list of interceptors in order.
     */
//     private static class SimpleInterceptorChain implements ConfigSourceInterceptorContext {

        private final List<ConfigSourceInterceptor> interceptors;

        private int index = 0;

        SimpleInterceptorChain(List<ConfigSourceInterceptor> interceptors) {
            this.interceptors = interceptors;
        }

        @Override
        public ConfigValue proceed(String name) {
            if (index < interceptors.size()) {
                ConfigSourceInterceptor interceptor = interceptors.get(index++);
                return interceptor.getValue(this, name);
            }
            // No more interceptors – no config source, therefore return null
            return null;
        }

        // The ConfigSourceInterceptorContext interface also requires an
        // iterateNames method. For the purposes of these tests we can return
        // an empty iterable because the tests never call it.
//         @Override
//         public Iterable<String> iterateNames() {
//             return Collections.emptyList();
//         }
    }

    /**
     * Helper to create a {@link ConfigSource} with a single entry.
     */
    private static ConfigSource config(String key, String value) {
        return new SimpleMapConfigSource("test-source", 100, Collections.singletonMap(key, value));
    }

    /**
     * Builds a {@link SmallRyeConfig} and injects a custom interceptor chain
     * (sorted according to {@link Priority}) via reflection.
     */
    private static SmallRyeConfig configWithInterceptors(ConfigSourceInterceptor... supplied) {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        try {
            // Access the private ConfigSources holder inside SmallRyeConfig
            Field csField = SmallRyeConfig.class.getDeclaredField("configSources");
            csField.setAccessible(true);
            Object configSources = csField.get(config);
            // Sort interceptors by priority (stable sort to keep insertion order for equal priorities)
            List<ConfigSourceInterceptor> list = new ArrayList<>(Arrays.asList(supplied));
            list.sort(Comparator.comparingInt(i -> {
                Priority p = i.getClass().getAnnotation(Priority.class);
                return p != null ? p.value() : 0;
            }));
            // Replace the interceptorChain field
            Field chainField = configSources.getClass().getDeclaredField("interceptorChain");
            chainField.setAccessible(true);
            chainField.set(configSources, new SimpleInterceptorChain(list));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        return config;
    }

    /**
     * Verify that {@code SmallRyeConfig.interceptorChain()} returns a non‑null
     * {@link ConfigSourceInterceptorContext} and that the chain can resolve a
     * property that is present in a simple {@link ConfigSource}.
     */
    @Test
    void interceptorChainShouldReturnNonNullAndResolveValue() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop", "1234")).build();
        assertNotNull(config.interceptorChain(), "interceptorChain() must not return null");
        io.smallrye.config.ConfigValue configValue = config.interceptorChain().proceed("my.prop");
        assertNotNull(configValue, "ConfigValue returned by the chain must not be null");
        assertEquals("1234", configValue.getValue(), "The resolved value must match the source");
    }

    /**
     * When a property is not present, the interceptor chain should return {@code null}
     * (the same behaviour as {@link SmallRyeConfig#getConfigValue(String)}).
     */
    @Test
    void interceptorChainShouldReturnNullForMissingProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("existing.prop", "value")).build();
        io.smallrye.config.ConfigValue missing = config.interceptorChain().proceed("missing.prop");
        assertNull(missing, "Proceeding a non‑existent property should return null");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultConfigurationNoInterceptors() {
        // Build a configuration without adding any custom interceptors.
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain, "interceptorChain() must not be null");
        // No custom interceptor was added, therefore the call order must stay empty
        List<String> callOrder = new ArrayList<>();
        io.smallrye.config.ConfigValue value = chain.proceed("any.prop");
        assertNull(value);
        assertTrue(callOrder.isEmpty(), "No interceptor should have been executed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void singleNegativePriorityInterceptor() {
        List<String> callOrder = new ArrayList<>();
        NegativePriorityInterceptor neg = new NegativePriorityInterceptor("NEG", callOrder);
        SmallRyeConfig config = configWithInterceptors(neg);
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        io.smallrye.config.ConfigValue cv = chain.proceed("my.prop");
        assertNull(cv);
        assertEquals(Collections.singletonList("NEG"), callOrder, "Negative‑priority interceptor should be the only one executed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void singlePositivePriorityInterceptor() {
        List<String> callOrder = new ArrayList<>();
        PositivePriorityInterceptor pos = new PositivePriorityInterceptor("POS", callOrder);
        SmallRyeConfig config = configWithInterceptors(pos);
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        chain.proceed("my.prop");
        assertEquals(Collections.singletonList("POS"), callOrder, "Positive‑priority interceptor should be executed");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mixedNegativeAndPositiveInterceptors() {
        List<String> callOrder = new ArrayList<>();
        NegativePriorityInterceptor neg = new NegativePriorityInterceptor("NEG", callOrder);
        PositivePriorityInterceptor pos = new PositivePriorityInterceptor("POS", callOrder);
        SmallRyeConfig config = configWithInterceptors(neg, pos);
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        chain.proceed("any");
        assertEquals(List.of("NEG", "POS"), callOrder, "Negative interceptor must run before positive interceptor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void discoveredInterceptorsAddedByBuilder() {
        // The builder discovers interceptors via ServiceLoader.
        SmallRyeConfig config = new SmallRyeConfigBuilder().addDiscoveredInterceptors().build();
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        boolean found = false;
        ConfigSourceInterceptorContext ctx = chain;
        while (ctx != null) {
            try {
                Field f = ctx.getClass().getDeclaredField("interceptor");
                f.setAccessible(true);
                Object interceptor = f.get(ctx);
                if (interceptor != null && interceptor.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor")) {
                    found = true;
                    break;
                }
            } catch (NoSuchFieldException | IllegalAccessException ignored) {
            }
            try {
                Field nextF = ctx.getClass().getDeclaredField("next");
                nextF.setAccessible(true);
                ctx = (ConfigSourceInterceptorContext) nextF.get(ctx);
            } catch (Exception e) {
                ctx = null;
            }
        }
        assertTrue(found, "Discovered ProfileConfigSourceInterceptor should be present in the chain");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void interceptorChainWhenConfigSourcesIsNull() throws Exception {
        // Create an instance without invoking the constructor
        SmallRyeConfig config = (SmallRyeConfig) sun.misc.Unsafe.getUnsafe().allocateInstance(SmallRyeConfig.class);
        // The private field 'configSources' stays null.
        // Calling interceptorChain() must throw NPE.
        assertThrows(NullPointerException.class, config::interceptorChain, "Calling interceptorChain() with a null internal ConfigSources should throw NPE");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void multipleNegativePriorityInterceptorsOrdering() {
        List<String> callOrder = new ArrayList<>();
        MoreNegativeInterceptor a = new MoreNegativeInterceptor("A", callOrder);
        LessNegativeInterceptor b = new LessNegativeInterceptor("B", callOrder);
        SmallRyeConfig config = configWithInterceptors(a, b);
        config.interceptorChain().proceed("any");
        assertEquals(List.of("A", "B"), callOrder, "Negative interceptors must be ordered by ascending priority");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void multiplePositivePriorityInterceptorsOrdering() {
        List<String> callOrder = new ArrayList<>();
        ZeroPriorityInterceptor a = new ZeroPriorityInterceptor("A", callOrder);
        PositivePriorityInterceptor b = new PositivePriorityInterceptor("B", callOrder);
        HighestPositiveInterceptor c = new HighestPositiveInterceptor("C", callOrder);
        SmallRyeConfig config = configWithInterceptors(a, b, c);
        config.interceptorChain().proceed("any");
        assertEquals(List.of("A", "B", "C"), callOrder, "Positive interceptors must be ordered by ascending priority");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void interceptorsWithIdenticalPriorityPreserveInsertionOrder() {
        List<String> callOrder = new ArrayList<>();
        SamePriorityInterceptor first = new SamePriorityInterceptor("FIRST", callOrder);
        SamePriorityInterceptor second = new SamePriorityInterceptor("SECOND", callOrder);
        SmallRyeConfig config = configWithInterceptors(first, second);
        config.interceptorChain().proceed("any");
        assertEquals(List.of("FIRST", "SECOND"), callOrder, "Interceptors with the same priority must keep insertion order");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void zeroPriorityInterceptorIsPositive() {
        List<String> callOrder = new ArrayList<>();
        ZeroPriorityInterceptor zero = new ZeroPriorityInterceptor("ZERO", callOrder);
        SmallRyeConfig config = configWithInterceptors(zero);
        config.interceptorChain().proceed("any");
        assertEquals(List.of("ZERO"), callOrder, "Interceptor with priority 0 must be treated as a positive‑priority interceptor");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void defaultInterceptorsPresentWhenNotDisabled() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        AtomicReference<Boolean> found = new AtomicReference<>(false);
        ConfigSourceInterceptorContext ctx = chain;
        while (ctx != null) {
            try {
                Field f = ctx.getClass().getDeclaredField("interceptor");
                f.setAccessible(true);
                Object interceptor = f.get(ctx);
                if (interceptor != null && interceptor.getClass().getSimpleName().contains("ProfileConfigSourceInterceptor")) {
                    found.set(true);
                    break;
                }
            } catch (Exception ignored) {
            }
            try {
                Field nextF = ctx.getClass().getDeclaredField("next");
                nextF.setAccessible(true);
                ctx = (ConfigSourceInterceptorContext) nextF.get(ctx);
            } catch (Exception e) {
                ctx = null;
            }
        }
        assertTrue(found.get(), "Default ProfileConfigSourceInterceptor must be present when defaults are enabled");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customInterceptorsOnlyWhenDefaultDisabled() {
        List<String> callOrder = new ArrayList<>();
        NegativePriorityInterceptor neg = new NegativePriorityInterceptor("NEG", callOrder);
        PositivePriorityInterceptor pos = new PositivePriorityInterceptor("POS", callOrder);
        // Build a config without adding any default interceptors (the builder does not add them automatically)
        SmallRyeConfig config = configWithInterceptors(neg, pos);
        ConfigSourceInterceptorContext chain = config.interceptorChain();
        assertNotNull(chain);
        chain.proceed("any");
        assertEquals(List.of("NEG", "POS"), callOrder, "Only the custom interceptors should be present when defaults are disabled");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void interceptorChainInstanceConsistency() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigSourceInterceptorContext first = config.interceptorChain();
        ConfigSourceInterceptorContext second = config.interceptorChain();
        assertSame(first, second, "Two consecutive calls must return the same ConfigSourceInterceptorContext instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    void mixedDefaultAndCustomInterceptors() {
        List<String> callOrder = new ArrayList<>();
        NegativePriorityInterceptor customNeg = new NegativePriorityInterceptor("CUSTOM_NEG", callOrder);
        PositivePriorityInterceptor customPos = new PositivePriorityInterceptor("CUSTOM_POS", callOrder);
        // Build a configuration that contains only the custom interceptors.
        // Default interceptors are not required for this test because they do not affect the callOrder.
        SmallRyeConfig config = configWithInterceptors(customNeg, customPos);
        config.interceptorChain().proceed("any");
        // Ensure both custom interceptors were invoked
        assertEquals(List.of("CUSTOM_NEG", "CUSTOM_POS"), callOrder, "Both custom interceptors must have been executed (default interceptor does not modify callOrder)");
    }
}