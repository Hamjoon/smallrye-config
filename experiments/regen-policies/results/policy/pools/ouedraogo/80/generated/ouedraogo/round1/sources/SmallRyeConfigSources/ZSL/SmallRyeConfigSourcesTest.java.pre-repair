package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigSources.ConfigValueConfigSourceWrapper;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;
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
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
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
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    /** Simple {@link ConfigSourceInterceptorContext} implementation used in the tests. */
    private static class SimpleContext implements ConfigSourceInterceptorContext {
        private final Iterator<String> fallbackNames;
        private final ConfigValue fallbackValue;

        SimpleContext(Iterator<String> fallbackNames, ConfigValue fallbackValue) {
            this.fallbackNames = fallbackNames;
            this.fallbackValue = fallbackValue;
        }

        @Override
        public ConfigValue proceed(String name) {
            return fallbackValue;
        }

        @Override
        public ConfigValue restart(String name) {
            // Not needed for current tests
            return fallbackValue;
        }

        @Override
        public Iterator<String> iterateNames() {
            return fallbackNames;
        }
    }

    /** Helper that creates a {@link ConfigSourceWithPriority} via reflection. */
    private ConfigSourceWithPriority createWithPriority(ConfigSource source, int priority) {
        try {
            // The real constructor is (ConfigSource source, int priority)
            return ConfigSourceWithPriority.class
                    .getDeclaredConstructor(ConfigSource.class, int.class)
                    .newInstance(source, priority);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testNegativeFlagIsPreserved() {
        ConfigSource cs = new SimpleConfigSource("pos", 100, Collections.emptyMap());
        ConfigSourceWithPriority withPriority = createWithPriority(cs, 200);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority), false);
        assertFalse(sources.negative());

        SmallRyeConfigSources negativeSources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority), true);
        assertTrue(negativeSources.negative());
    }

    @Test
    public void testGetValueFoundReturnsWrappedConfigValue() {
        Map<String, String> props = new HashMap<>();
        props.put("my.prop", "myValue");
        ConfigSource cs = new SimpleConfigSource("testSource", 300, props);
        ConfigSourceWithPriority withPriority = createWithPriority(cs, 400);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority), false);

        // Context that would return null if invoked – we never expect it to be called
        SimpleContext ctx = new SimpleContext(Collections.emptyIterator(),
                ConfigValue.builder().withName("fallback").withValue("fallback").build());

        ConfigValue result = sources.getValue(ctx, "my.prop");
        assertNotNull(result);
        assertEquals("my.prop", result.getName());
        assertEquals("myValue", result.getValue());
        assertEquals("testSource", result.getConfigSourceName());
        assertEquals(300, result.getConfigSourceOrdinal());
        assertEquals(0, result.getConfigSourcePosition()); // first source => position 0
    }

    @Test
    public void testGetValueNotFoundFallsBackToContext() {
        ConfigSource cs = new SimpleConfigSource("empty", 100, Collections.emptyMap());
        ConfigSourceWithPriority withPriority = createWithPriority(cs, 200);
        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Collections.singletonList(withPriority), false);

        ConfigValue fallback = ConfigValue.builder()
                .withName("fallback")
                .withValue("fallbackValue")
                .build();

        SimpleContext ctx = new SimpleContext(Collections.emptyIterator(), fallback);

        ConfigValue result = sources.getValue(ctx, "unknown.prop");
        assertSame(fallback, result);
    }

    @Test
    public void testIterateNamesAggregatesAllNames() {
        Map<String, String> props1 = new HashMap<>();
        props1.put("a", "1");
        props1.put("b", "2");
        ConfigSource cs1 = new SimpleConfigSource("source1", 100, props1);
        ConfigSourceWithPriority p1 = createWithPriority(cs1, 150);

        Map<String, String> props2 = new HashMap<>();
        props2.put("c", "3");
        ConfigSource cs2 = new SimpleConfigSource("source2", 200, props2);
        ConfigSourceWithPriority p2 = createWithPriority(cs2, 250);

        SmallRyeConfigSources sources = new SmallRyeConfigSources(
                Arrays.asList(p1, p2), false);

        // Context provides an extra name "d"
        SimpleContext ctx = new SimpleContext(Collections.singleton("d").iterator(),
                ConfigValue.builder().withName("fallback").withValue("fallback").build());

        Iterator<String> iterator = sources.iterateNames(ctx);
        Set<String> collected = new HashSet<>();
        iterator.forEachRemaining(collected::add);

        assertThat(collected, containsInAnyOrder("a", "b", "c", "d"));
    }

    @Test
    public void testWrapperWrapReturnsSameInstanceWhenAlreadyConfigValueConfigSource() {
        // Create a dummy ConfigValueConfigSource implementation
        ConfigValueConfigSource dummy = new ConfigValueConfigSource() {
            @Override
            public ConfigValue getConfigValue(String propertyName) {
                return null;
            }

            @Override
            public Map<String, ConfigValue> getConfigValueProperties() {
                return Collections.emptyMap();
            }

            @Override
            public String getName() {
                return "dummy";
            }

            @Override
            public int getOrdinal() {
                return 0;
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
            public Map<String, String> getProperties() {
                return Collections.emptyMap();
            }
        };

        ConfigValueConfigSource wrapped = ConfigValueConfigSourceWrapper.wrap(dummy);
        // Since dummy already implements ConfigValueConfigSource, the wrapper must return it unchanged
        assertSame(dummy, wrapped);
    }

    @Test
    public void testConfigValueConfigSourceWrapperBehaviour() {
        Map<String, String> props = new HashMap<>();
        props.put("key1", "val1");
        props.put("key2", "val2");
        SimpleConfigSource source = new SimpleConfigSource("mySource", 123, props);

        ConfigValueConfigSource wrapper = ConfigValueConfigSourceWrapper.wrap(source);

        // getConfigValue
        ConfigValue cv = wrapper.getConfigValue("key1");
        assertNotNull(cv);
        assertEquals("key1", cv.getName());
        assertEquals("val1", cv.getValue());
        assertEquals("mySource", cv.getConfigSourceName());
        assertEquals(123, cv.getConfigSourceOrdinal());

        // getConfigValue for missing key returns null
        assertNull(wrapper.getConfigValue("missing"));

        // getConfigValueProperties contains both keys
        Map<String, ConfigValue> cvMap = wrapper.getConfigValueProperties();
        assertEquals(2, cvMap.size());
        assertTrue(cvMap.containsKey("key1"));
        assertTrue(cvMap.containsKey("key2"));
        assertEquals("val2", cvMap.get("key2").getValue());

        // getProperties returns original map (unmodifiable view)
        Map<String, String> rawProps = wrapper.getProperties();
        assertEquals(props, rawProps);

        // getValue delegates correctly
        assertEquals("val2", wrapper.getValue("key2"));
        assertNull(wrapper.getValue("unknown"));

        // getPropertyNames
        Set<String> names = wrapper.getPropertyNames();
        assertEquals(new HashSet<>(Arrays.asList("key1", "key2")), names);

        // name and ordinal
        assertEquals("mySource", wrapper.getName());
        assertEquals(123, wrapper.getOrdinal());
    }
}
