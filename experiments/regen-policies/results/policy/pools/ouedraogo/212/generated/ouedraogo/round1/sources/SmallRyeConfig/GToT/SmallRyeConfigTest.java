package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * Simple {@link ConfigSource} implementation that stores a map of properties.
     */
    private static class SimpleConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> props;

        SimpleConfigSource(String name, int ordinal, Map<String, String> props) {
            this.name = name;
            this.ordinal = ordinal;
            this.props = new HashMap<>(props);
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

    /**
     * Helper to build a {@link SmallRyeConfig} with a single {@link SimpleConfigSource}
     * containing the supplied properties.
     */
    private SmallRyeConfig buildConfig(Map<String, String> properties) {
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, properties);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(source)
                // disable all default/discovered sources & interceptors to keep the environment deterministic
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false);
        return builder.build();
    }

    @Test
    public void testGetValueSimple() {
        Map<String, String> props = new HashMap<>();
        props.put("my.int", "42");
        SmallRyeConfig config = buildConfig(props);

        int value = config.getValue("my.int", Integer.class);
        assertEquals(42, value);
    }

    @Test
    public void testGetValueMissingPropertyThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        try {
            config.getValue("missing.prop", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testGetValueEmptyStringThrows() {
        Map<String, String> props = new HashMap<>();
        props.put("empty.prop", "");
        SmallRyeConfig config = buildConfig(props);

        try {
            config.getValue("empty.prop", String.class);
            fail("Expected NoSuchElementException for empty string property");
        } catch (NoSuchElementException e) {
            // expected
        }
    }

    @Test
    public void testGetOptionalValuePresent() {
        Map<String, String> props = new HashMap<>();
        props.put("opt.prop", "hello");
        SmallRyeConfig config = buildConfig(props);

        Optional<String> opt = config.getOptionalValue("opt.prop", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    public void testGetOptionalValueAbsent() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        Optional<String> opt = config.getOptionalValue("no.such", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetValuesListFromIndexedProperties() {
        Map<String, String> props = new HashMap<>();
        props.put("my.list[0]", "alpha");
        props.put("my.list[1]", "beta");
        props.put("my.list[2]", "gamma");
        SmallRyeConfig config = buildConfig(props);

        List<String> values = config.getValues("my.list", String.class);
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), values);
    }

    @Test
    public void testGetIndexedProperties() {
        Map<String, String> props = new HashMap<>();
        props.put("arr[0]", "x");
        props.put("arr[1]", "y");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("arr");
        assertEquals(Arrays.asList("arr[0]", "arr[1]"), indexed);
    }

    @Test
    public void testGetMapKeysAndValues() {
        Map<String, String> props = new HashMap<>();
        props.put("my.map.key1", "v1");
        props.put("my.map.key2", "v2");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> map = config.getValues("my.map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    @Test
    public void testGetMapIndexedValues() {
        Map<String, String> props = new HashMap<>();
        props.put("my.maplist.key[0]", "a");
        props.put("my.maplist.key[1]", "b");
        props.put("my.maplist.other[0]", "c");
        SmallRyeConfig config = buildConfig(props);

        Map<String, List<String>> map = config.getValues("my.maplist",
                String.class,
                String.class,
                ArrayList::new);

        assertEquals(2, map.size());
        assertEquals(Arrays.asList("a", "b"), map.get("key"));
        assertEquals(Collections.singletonList("c"), map.get("other"));
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "value");
        props.put("empty.prop", "");
        SmallRyeConfig config = buildConfig(props);

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    @Test
    public void testConvertUtilityMethod() {
        Map<String, String> props = Collections.emptyMap();
        SmallRyeConfig config = buildConfig(props);

        Integer i = config.convert("1234", Integer.class);
        assertEquals(Integer.valueOf(1234), i);

        // null conversion should return null
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testConverterExceptionPropagation() {
        Map<String, String> props = new HashMap<>();
        props.put("bad.bool", "notABoolean");
        SmallRyeConfig config = buildConfig(props);

        try {
            // Boolean conversion should fail and be wrapped in IllegalArgumentException from ConfigMessages
            config.getValue("bad.bool", Boolean.class);
            fail("Expected IllegalArgumentException for bad boolean conversion");
        } catch (IllegalArgumentException e) {
            // Expected: the message contains the property name and the original cause
            assertTrue(e.getMessage().contains("bad.bool"));
        }
    }

    @Test
    public void testGetValuesWhenNoIndexedPropertiesFallBackToCommaSeparated() {
        Map<String, String> props = new HashMap<>();
        props.put("comma.list", "one,two,three");
        SmallRyeConfig config = buildConfig(props);

        List<String> list = config.getValues("comma.list", String.class);
        // The default collection converter splits on commas, so we expect three elements
        assertEquals(Arrays.asList("one", "two", "three"), list);
    }

    @Test
    public void testGetOptionalValuesIndexed() {
        Map<String, String> props = new HashMap<>();
        props.put("optlist[0]", "first");
        props.put("optlist[1]", "second");
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> opt = config.getOptionalValues("optlist", String.class);
        assertTrue(opt.isPresent());
        assertEquals(Arrays.asList("first", "second"), opt.get());
    }

    @Test
    public void testGetOptionalValuesEmptyIndexedReturnsEmptyOptional() {
        Map<String, String> props = new HashMap<>();
        // No indexed properties for the name
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> opt = config.getOptionalValues("nothing", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetRawValue() {
        Map<String, String> props = new HashMap<>();
        props.put("raw.prop", "rawValue");
        SmallRyeConfig config = buildConfig(props);

        assertEquals("rawValue", config.getRawValue("raw.prop"));
        assertNull(config.getRawValue("missing.prop"));
    }
}
