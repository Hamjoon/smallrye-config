package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.io.Serializable;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /** Simple {@link ConfigSource} implementation used for tests. */
    static class SimpleConfigSource implements ConfigSource, Serializable {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleConfigSource(String name, int ordinal, Map<String, String> properties) {
            this.name = name;
            this.ordinal = ordinal;
            this.properties = new HashMap<>(properties);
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
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }
    }

    /** Helper to build a {@link SmallRyeConfig} with a deterministic set of properties. */
    private SmallRyeConfig buildConfig(Map<String, String> props) {
        SimpleConfigSource source = new SimpleConfigSource("test-source", 100, props);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false)
                .withSources(source);
        return builder.build();
    }

    @Test
    public void testGetValueAndRawValue() {
        Map<String, String> props = new HashMap<>();
        props.put("simple.prop", "hello");
        SmallRyeConfig config = buildConfig(props);

        // raw value
        assertEquals("hello", config.getRawValue("simple.prop"));

        // typed value (String)
        assertEquals("hello", config.getValue("simple.prop", String.class));

        // typed value (Integer) – conversion using built‑in converters
        props.put("int.prop", "42");
        config = buildConfig(props);
        assertEquals(Integer.valueOf(42), config.getValue("int.prop", Integer.class));
    }

    @Test
    public void testOptionalValue() {
        Map<String, String> props = new HashMap<>();
        props.put("present", "value");
        SmallRyeConfig config = buildConfig(props);

        Optional<String> present = config.getOptionalValue("present", String.class);
        assertTrue(present.isPresent());
        assertEquals("value", present.get());

        Optional<String> missing = config.getOptionalValue("missing", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("exists", "yes");
        props.put("empty", "");
        SmallRyeConfig config = buildConfig(props);

        assertTrue(config.isPropertyPresent("exists"));
        assertFalse(config.isPropertyPresent("empty")); // empty string is not considered present
        assertFalse(config.isPropertyPresent("unknown"));
    }

    @Test
    public void testGetValuesList() {
        Map<String, String> props = new HashMap<>();
        props.put("list[0]", "first");
        props.put("list[1]", "second");
        SmallRyeConfig config = buildConfig(props);

        List<String> values = config.getValues("list", String.class);
        assertThat(values, contains("first", "second"));
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = new HashMap<>();
        props.put("items[2]", "c");
        props.put("items[0]", "a");
        props.put("items[1]", "b");
        SmallRyeConfig config = buildConfig(props);

        List<String> indexed = config.getIndexedProperties("items");
        assertThat(indexed, contains("items[0]", "items[1]", "items[2]"));

        List<Integer> indexes = config.getIndexedPropertiesIndexes("items");
        assertThat(indexes, contains(0, 1, 2));
    }

    @Test
    public void testGetMapKeysAndValues() {
        Map<String, String> props = new HashMap<>();
        props.put("myMap.keyA", "valueA");
        props.put("myMap.keyB", "valueB");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> keys = config.getMapKeys("myMap");
        assertEquals(2, keys.size());
        assertTrue(keys.containsKey("keyA"));
        assertTrue(keys.containsKey("keyB"));

        Map<String, String> map = config.getValues("myMap", String.class, String.class);
        assertEquals("valueA", map.get("keyA"));
        assertEquals("valueB", map.get("keyB"));
    }

    @Test
    public void testGetMapIndexedKeysAndValues() {
        Map<String, String> props = new HashMap<>();
        // two logical keys (a and b) each with two indexed entries
        props.put("indexed[0].a", "v0a");
        props.put("indexed[1].a", "v1a");
        props.put("indexed[0].b", "v0b");
        props.put("indexed[1].b", "v1b");
        SmallRyeConfig config = buildConfig(props);

        Map<String, String> indexedKeys = config.getMapIndexedKeys("indexed");
        assertEquals(2, indexedKeys.size());
        assertTrue(indexedKeys.containsKey("a"));
        assertTrue(indexedKeys.containsKey("b"));

        // Retrieve map where each key maps to a collection of values
        Map<String, List<String>> result = config.getValues("indexed",
                String.class, String.class, ArrayList::new);
        assertEquals(2, result.size());
        assertThat(result.get("a"), contains("v0a", "v1a"));
        assertThat(result.get("b"), contains("v0b", "v1b"));
    }

    @Test
    public void testOptionalValuesCollection() {
        Map<String, String> props = new HashMap<>();
        props.put("optList[0]", "one");
        props.put("optList[1]", "two");
        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> opt = config.getOptionalValues("optList", String.class);
        assertTrue(opt.isPresent());
        assertThat(opt.get(), contains("one", "two"));

        // missing collection returns empty optional
        Optional<List<String>> missing = config.getOptionalValues("missing", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testPropertyNamesAndLatestPropertyNames() {
        Map<String, String> props = new HashMap<>();
        props.put("p1", "v1");
        props.put("p2", "v2");
        SmallRyeConfig config = buildConfig(props);

        Iterable<String> names = config.getPropertyNames();
        List<String> nameList = new ArrayList<>();
        names.forEach(nameList::add);
        assertThat(nameList, containsInAnyOrder("p1", "p2"));

        // latest should be identical in this simple case
        Iterable<String> latest = config.getLatestPropertyNames();
        List<String> latestList = new ArrayList<>();
        latest.forEach(latestList::add);
        assertThat(latestList, containsInAnyOrder("p1", "p2"));
    }

    @Test
    public void testGetConfigSourceByName() {
        Map<String, String> props = new HashMap<>();
        props.put("foo", "bar");
        SimpleConfigSource source = new SimpleConfigSource("my-source", 200, props);
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .withSources(source);
        SmallRyeConfig config = builder.build();

        Optional<ConfigSource> opt = config.getConfigSource("my-source");
        assertTrue(opt.isPresent());
        assertEquals("my-source", opt.get().getName());
        assertEquals("bar", opt.get().getValue("foo"));
    }

    @Test
    public void testUnwrapAndProfiles() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // unwrap to Config should return the same instance
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        // profiles list should be empty when no profile source is configured
        assertTrue(config.getProfiles().isEmpty());
    }

    @Test
    public void testGetConfigMappingNotFound() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // Define a dummy interface without @ConfigMapping – mapping will be absent
        interface DummyMapping {}

        try {
            config.getConfigMapping(DummyMapping.class);
            fail("Expected NoSuchElementException for missing mapping");
        } catch (NoSuchElementException e) {
            // Expected path
            assertThat(e.getMessage(), containsString("mappingNotFound"));
        }
    }

    @Test
    public void testRequireConverterThrowsWhenMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        class UnknownType {}

        try {
            config.requireConverter(UnknownType.class);
            fail("Expected IllegalArgumentException for unknown converter");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("noRegisteredConverter"));
        }
    }

    @Test
    public void testGetConfigValueFallback() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // No property defined – should get a ConfigValue with null value
        ConfigValue cv = config.getConfigValue("nonexistent");
        assertNotNull(cv);
        assertNull(cv.getValue());
        assertEquals("nonexistent", cv.getName());
    }
}
