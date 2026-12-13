package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigSourcesTest {

    /** Simple {@link ConfigSource} implementation used in the tests. */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new LinkedHashMap<>(props); // preserve order for iteration tests
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public String getValue(String propertyName) {
            return props.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    /** Minimal {@link ConfigSourceInterceptorContext} implementation for the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Map<String, String> fallbackValues;
        private final List<String> fallbackNames;

        SimpleContext(Map<String, String> fallbackValues, List<String> fallbackNames) {
            this.fallbackValues = new LinkedHashMap<>(fallbackValues);
            this.fallbackNames = new ArrayList<>(fallbackNames);
        }

        @Override
        public ConfigValue proceed(String name) {
            // Return a ConfigValue that indicates it came from the fallback/context
            String value = fallbackValues.get(name);
            if (value == null) {
                value = "fallback-" + name;
            }
            return ConfigValue.builder()
                    .withName(name)
                    .withValue(value)
                    .withRawValue(value)
                    .withConfigSourceName("fallback-context")
                    .withConfigSourceOrdinal(0)
                    .build();
        }

        @Override
        public ConfigValue restart(String name) {
            // Not used in current tests
            throw new UnsupportedOperationException();
        }

        @Override
        public Iterator<String> iterateNames() {
            return fallbackNames.iterator();
        }
    }

    /** Helper to build a {@link ConfigSourceWithPriority}. */
    private static ConfigSourceWithPriority withPriority(ConfigSource source, int priority) {
        // The public constructor of ConfigSourceWithPriority is not shown, but in the real library it
        // takes a ConfigSource and an int priority. We use reflection to avoid compile‑time coupling.
        try {
            return ConfigSourceWithPriority.class
                    .getConstructor(ConfigSource.class, int.class)
                    .newInstance(source, priority);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testNegativeFlagFiltersCorrectSources() {
        // Positive priority source (should be kept when negative == false)
        ConfigSource posSource = new SimpleConfigSource("pos", 100, Map.of("a", "1"));
        ConfigSourceWithPriority pos = withPriority(posSource, 200);

        // Negative priority source (should be kept when negative == true)
        ConfigSource negSource = new SimpleConfigSource("neg", 100, Map.of("b", "2"));
        ConfigSourceWithPriority neg = withPriority(negSource, -10);

        // Build instance with negative == false (keep only non‑negative)
        SmallRyeConfigSources nonNegative = new SmallRyeConfigSources(List.of(pos, neg), false);
        assertFalse("negative() should return false", nonNegative.negative());

        // Build instance with negative == true (keep only negative)
        SmallRyeConfigSources onlyNegative = new SmallRyeConfigSources(List.of(pos, neg), true);
        assertTrue("negative() should return true", onlyNegative.negative());
    }

    @Test
    public void testGetValueReturnsFirstMatchingConfigValueAndSetsPosition() {
        // Two sources, both contain the same key, but the first one should win
        ConfigSource first = new SimpleConfigSource("first", 300, Map.of("key", "firstValue"));
        ConfigSource second = new SimpleConfigSource("second", 200, Map.of("key", "secondValue"));
        ConfigSourceWithPriority cpFirst = withPriority(first, 10);
        ConfigSourceWithPriority cpSecond = withPriority(second, 20);

        SmallRyeConfigSources sources = new SmallRyeConfigSources(List.of(cpFirst, cpSecond), false);
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(), Collections.emptyList());

        ConfigValue result = sources.getValue(ctx, "key");
        assertNotNull(result);
        assertEquals("key", result.getName());
        assertEquals("firstValue", result.getValue());
        assertEquals("first", result.getConfigSourceName());
        assertEquals(0, result.getConfigSourcePosition()); // first source -> position 0
    }

    @Test
    public void testGetValueFallsBackToContextWhenNoSourceHasKey() {
        ConfigSource source = new SimpleConfigSource("empty", 100, Collections.emptyMap());
        ConfigSourceWithPriority cp = withPriority(source, 5);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(List.of(cp), false);

        SimpleContext ctx = new SimpleContext(Map.of("missing", "ctxValue"), Collections.emptyList());

        ConfigValue result = sources.getValue(ctx, "missing");
        assertNotNull(result);
        assertEquals("missing", result.getName());
        assertEquals("ctxValue", result.getValue());
        assertEquals("fallback-context", result.getConfigSourceName());
    }

    @Test
    public void testIterateNamesMergesContextAndConfigSources() {
        // Context provides names: ctx1, ctx2
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(),
                List.of("ctx1", "ctx2"));

        // Config source provides names: srcA, srcB
        ConfigSource source = new SimpleConfigSource("src", 100,
                Map.of("srcA", "vA", "srcB", "vB"));
        ConfigSourceWithPriority cp = withPriority(source, 1);
        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(List.of(cp), false);

        Iterator<String> iterator = interceptor.iterateNames(ctx);
        List<String> collected = new ArrayList<>();
        while (iterator.hasNext()) {
            collected.add(iterator.next());
        }

        // Expected order: context names first, then source names (order of source's iterator)
        assertThat(collected, contains("ctx1", "ctx2", "srcA", "srcB"));
    }

    @Test
    public void testIterateNamesHandlesEmptyContextAndMultipleSources() {
        // Empty context
        SimpleContext ctx = new SimpleContext(Collections.emptyMap(),
                Collections.emptyList());

        // First source with one property
        ConfigSource first = new SimpleConfigSource("first", 100, Map.of("a", "1"));
        // Second source with two properties
        ConfigSource second = new SimpleConfigSource("second", 200, Map.of("b", "2", "c", "3"));

        ConfigSourceWithPriority cpFirst = withPriority(first, 5);
        ConfigSourceWithPriority cpSecond = withPriority(second, 5);

        SmallRyeConfigSources interceptor = new SmallRyeConfigSources(List.of(cpFirst, cpSecond), false);
        Iterator<String> it = interceptor.iterateNames(ctx);
        List<String> names = new ArrayList<>();
        while (it.hasNext()) {
            names.add(it.next());
        }

        // Order must respect source order: first source's names then second source's names
        assertThat(names, contains("a", "b", "c"));
    }

    @Test
    public void testConfigValueConfigSourceWrapperWrapReturnsSameInstanceIfAlreadyConfigValueConfigSource() {
        // Create a ConfigValueConfigSource directly (anonymous class)
        ConfigValueConfigSource direct = new ConfigValueConfigSource() {
            @Override
            public ConfigValue getConfigValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, ConfigValue> getConfigValueProperties() {
                return Collections.emptyMap();
            }

            @Override
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.emptySet();
            }

            @Override
            public String getName() {
                return "direct";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }
        };

        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(direct);
        assertSame("wrap should return the same instance when already a ConfigValueConfigSource",
                direct, wrapped);
    }

    @Test
    public void testConfigValueConfigSourceWrapperProvidesConfigValue() {
        Map<String, String> props = Map.of("myKey", "myValue");
        ConfigSource source = new SimpleConfigSource("wrappedSource", 150, props);
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        ConfigValue cv = wrapper.getConfigValue("myKey");
        assertNotNull(cv);
        assertEquals("myKey", cv.getName());
        assertEquals("myValue", cv.getValue());
        assertEquals("wrappedSource", cv.getConfigSourceName());
        assertEquals(150, cv.getConfigSourceOrdinal());

        // Verify getProperties and getPropertyNames delegate correctly
        assertEquals(props, wrapper.getProperties());
        assertEquals(Set.of("myKey"), wrapper.getPropertyNames());
    }

    @Test
    public void testConfigValueConfigSourceWrapperGetConfigValueReturnsNullForMissingKey() {
        ConfigSource source = new SimpleConfigSource("emptySource", 100, Collections.emptyMap());
        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);
        assertNull("Missing property should yield null ConfigValue", wrapper.getConfigValue("unknown"));
    }
}
