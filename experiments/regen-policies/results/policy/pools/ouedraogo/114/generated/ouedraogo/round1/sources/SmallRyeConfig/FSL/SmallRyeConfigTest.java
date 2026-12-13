package io.smallrye.config;
import io.smallrye.config.SmallRyeConfig.ConfigSourceWithPriority;


import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfigBuilder.InterceptorWithPriority;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config._private.ConfigLogging;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.SmallRyeConfigBuilderCustomizer;
import io.smallrye.config.SecretKeysHandler;
import io.smallrye.config.SecretKeysHandlerFactory;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigSourceWithPriority;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.*;
import java.util.function.*;
import java.util.stream.*;

public class SmallRyeConfigTest {

    /** Simple in‑memory ConfigSource used for tests. */
    private static class TestConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        TestConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new LinkedHashMap<>(props); // preserve insertion order for deterministic iteration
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

    /** Simple Converter that parses an Integer from a string. */
    private static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            if (value == null) {
                throw new IllegalArgumentException("null value");
            }
            return Integer.valueOf(value);
        }
    }

    /** Simple Converter that parses a Boolean from a string. */
    private static class BooleanConverter implements Converter<Boolean> {
        @Override
        public Boolean convert(String value) {
            if (value == null) {
                throw new IllegalArgumentException("null value");
            }
            return Boolean.valueOf(value);
        }
    }

    /** Helper to build a SmallRyeConfig with a single TestConfigSource. */
    private SmallRyeConfig buildConfig(Map<String, String> properties) {
        TestConfigSource source = new TestConfigSource("test", 100, properties);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                .withConverter(Integer.class, 100, new IntegerConverter())
                .withConverter(Boolean.class, 100, new BooleanConverter());
        return builder.build();
    }

    @Test
    public void testGetValueSimpleTypes() {
        Map<String, String> props = new HashMap<>();
        props.put("app.name", "myapp");
        props.put("app.port", "8080");
        props.put("app.enabled", "true");
        SmallRyeConfig config = buildConfig(props);

        assertEquals("myapp", config.getValue("app.name", String.class));
        assertEquals(Integer.valueOf(8080), config.getValue("app.port", Integer.class));
        assertEquals(Boolean.TRUE, config.getValue("app.enabled", Boolean.class));
    }

    @Test
    public void testGetValueArray() {
        Map<String, String> props = new HashMap<>();
        props.put("numbers[0]", "10");
        props.put("numbers[1]", "20");
        props.put("numbers[2]", "30");
        SmallRyeConfig config = buildConfig(props);

        Integer[] array = config.getValue("numbers", Integer[].class);
        assertArrayEquals(new Integer[]{10, 20, 30}, array);
    }

    @Test
    public void testGetValuesCollectionLegacyAndIndexed() {
        Map<String, String> props = new HashMap<>();
        // legacy comma‑separated
        props.put("colors", "red,green,blue");
        // indexed style
        props.put("fruits[0]", "apple");
        props.put("fruits[1]", "banana");
        SmallRyeConfig config = buildConfig(props);

        List<String> colors = config.getValues("colors", String.class);
        assertEquals(Arrays.asList("red", "green", "blue"), colors);

        List<String> fruits = config.getValues("fruits", String.class);
        assertEquals(Arrays.asList("apple", "banana"), fruits);
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = new HashMap<>();
        props.put("servers[2].host", "host2");
        props.put("servers[0].host", "host0");
        props.put("servers[1].host", "host1");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("servers");
        // The method should return the full property names that contain the index.
        assertEquals(Arrays.asList("servers[0].host", "servers[1].host", "servers[2].host"), indexed);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("servers");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    public void testGetMapKeysAndValues() {
        Map<String, String> props = new HashMap<>();
        props.put("db.url", "jdbc:h2:mem:test");
        props.put("db.user", "sa");
        props.put("db.password", "secret");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> keys = config.getMapKeys("db");
        assertEquals(3, keys.size());
        assertTrue(keys.containsKey("url"));
        assertTrue(keys.containsKey("user"));
        assertTrue(keys.containsKey("password"));

        // Convert values to String (default) – the map should contain the raw values.
        Map<String, String> map = config.getValues("db", String.class, String.class);
        assertEquals("jdbc:h2:mem:test", map.get("url"));
        assertEquals("sa", map.get("user"));
        assertEquals("secret", map.get("password"));
    }

    @Test
    public void testGetMapIndexedValues() {
        Map<String, String> props = new HashMap<>();
        props.put("servers.host[0]", "host0");
        props.put("servers.host[1]", "host1");
        props.put("servers.port[0]", "8080");
        props.put("servers.port[1]", "9090");
        SmallRyeConfig config = buildConfig(props);

        // Map where each key maps to a collection of values.
        Map<String, List<String>> map = config.getValues("servers",
                String.class,
                String.class,
                HashMap::new,
                ArrayList::new);

        assertEquals(2, map.get("host").size());
        assertEquals(Arrays.asList("host0", "host1"), map.get("host"));
        assertEquals(Arrays.asList("8080", "9090"), map.get("port"));
    }

    @Test
    public void testOptionalValues() {
        Map<String, String> props = new HashMap<>();
        props.put("opt.value", "present");
        props.put("list[0]", "a");
        props.put("list[1]", "b");
        SmallRyeConfig config = buildConfig(props);

        Optional<String> present = config.getOptionalValue("opt.value", String.class);
        assertTrue(present.isPresent());
        assertEquals("present", present.get());

        Optional<String> missing = config.getOptionalValue("non.existent", String.class);
        assertFalse(missing.isPresent());

        Optional<List<String>> list = config.getOptionalValues("list", String.class);
        assertTrue(list.isPresent());
        assertEquals(Arrays.asList("a", "b"), list.get());

        Optional<List<String>> missingList = config.getOptionalValues("missinglist", String.class);
        assertFalse(missingList.isPresent());
    }

    @Test
    public void testConvertValueErrorHandling() {
        Map<String, String> props = new HashMap<>();
        props.put("valid.int", "123");
        props.put("invalid.int", "abc");
        props.put("empty.string", "");
        SmallRyeConfig config = buildConfig(props);

        // Valid conversion
        Integer i = config.getValue("valid.int", Integer.class);
        assertEquals(Integer.valueOf(123), i);

        // Invalid conversion should throw IllegalArgumentException wrapped in ConfigMessages
        try {
            config.getValue("invalid.int", Integer.class);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Empty string should lead to NoSuchElementException
        try {
            config.getValue("empty.string", String.class);
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }

        // Missing property should also cause NoSuchElementException
        try {
            config.getValue("missing.prop", String.class);
            fail("Expected NoSuchElementException");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testGetRawValueAndIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "value");
        props.put("empty.prop", "");
        SmallRyeConfig config = buildConfig(props);

        assertEquals("value", config.getRawValue("present.prop"));
        assertNull(config.getRawValue("non.existent"));

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("non.existent"));
    }

    @Test
    public void testGetConfigSourceAndPropertyNames() {
        Map<String, String> props = new HashMap<>();
        props.put("a", "1");
        props.put("b", "2");
        TestConfigSource source = new TestConfigSource("mySource", 200, props);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withSources(source);
        SmallRyeConfig config = builder.build();

        Optional<ConfigSource> opt = config.getConfigSource("mySource");
        assertTrue(opt.isPresent());
        assertEquals(source, opt.get());

        // Verify that property names contain both keys
        Iterable<String> names = config.getPropertyNames();
        List<String> nameList = StreamSupport.stream(names.spliterator(), false).collect(Collectors.toList());
        assertThat(nameList, Matchers.containsInAnyOrder("a", "b"));
    }

    @Test
    public void testUnwrapAndProfiles() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withProfile("dev")
                .withProfiles(Arrays.asList("test", "prod"));
        SmallRyeConfig config = builder.build();

        // unwrap should return the config itself when casting to Config
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        // profiles list should contain all added profiles in order
        List<String> profiles = config.getProfiles();
        assertEquals(Arrays.asList("dev", "test", "prod"), profiles);
    }

    @Test
    public void testGetMappingsAndConvertersCache() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withConverter(Integer.class, 100, new IntegerConverter());
        SmallRyeConfig config = builder.build();

        // No mappings have been added – the map should be empty
        assertTrue(config.getMappings().isEmpty());

        // Require a converter that already exists (Integer) – should return the same instance
        Converter<Integer> conv1 = config.requireConverter(Integer.class);
        Converter<Integer> conv2 = config.requireConverter(Integer.class);
        assertSame(conv1, conv2);
    }
}
