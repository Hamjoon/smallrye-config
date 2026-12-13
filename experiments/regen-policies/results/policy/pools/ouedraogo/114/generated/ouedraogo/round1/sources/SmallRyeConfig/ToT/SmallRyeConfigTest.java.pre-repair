package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * Simple {@link ConfigSource} implementation used for the tests.
     */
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

    /**
     * Helper method to build a {@link SmallRyeConfig} instance with a deterministic set of properties.
     */
    private SmallRyeConfig buildConfig(Map<String, String> properties) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .withSources(new SimpleConfigSource("test-source", 100, properties));
        return builder.build();
    }

    @Test
    public void testGetValueSimpleTypes() {
        Map<String, String> props = new HashMap<>();
        props.put("int.prop", "42");
        props.put("bool.prop", "true");
        props.put("empty.prop", "");

        SmallRyeConfig config = buildConfig(props);

        // Integer conversion – normal case
        assertEquals(Integer.valueOf(42), config.getValue("int.prop", Integer.class));

        // Boolean conversion – normal case
        assertEquals(Boolean.TRUE, config.getValue("bool.prop", Boolean.class));

        // Empty string should be treated as missing – expect NoSuchElementException
        try {
            config.getValue("empty.prop", String.class);
            fail("Expected NoSuchElementException for empty property");
        } catch (NoSuchElementException e) {
            // expected
        }

        // Missing property – expect NoSuchElementException
        try {
            config.getValue("missing.prop", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException e) {
            // expected
        }

        // Conversion error – illegal number format
        props.put("bad.int", "not-a-number");
        config = buildConfig(props);
        try {
            config.getValue("bad.int", Integer.class);
            fail("Expected IllegalArgumentException for bad integer conversion");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testGetValuesListAndIndexed() {
        Map<String, String> props = new HashMap<>();
        props.put("list[0]", "alpha");
        props.put("list[1]", "beta");
        props.put("list[2]", "gamma");
        props.put("indexed[0]", "10");
        props.put("indexed[1]", "20");

        SmallRyeConfig config = buildConfig(props);

        // List conversion using indexed properties
        List<String> list = config.getValues("list", String.class);
        assertEquals(Arrays.asList("alpha", "beta", "gamma"), list);

        // List of integers from indexed properties
        List<Integer> ints = config.getValues("indexed", Integer.class);
        assertEquals(Arrays.asList(10, 20), ints);
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        Map<String, String> props = new HashMap<>();
        props.put("array[2]", "c");
        props.put("array[0]", "a");
        props.put("array[1]", "b");

        SmallRyeConfig config = buildConfig(props);

        List<String> indexedProps = config.getIndexedProperties("array");
        assertEquals(Arrays.asList("array[0]", "array[1]", "array[2]"), indexedProps);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("array");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    public void testGetValuesMap() {
        Map<String, String> props = new HashMap<>();
        props.put("map.key1", "value1");
        props.put("map.key2", "value2");

        SmallRyeConfig config = buildConfig(props);

        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    @Test
    public void testGetOptionalValue() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "123");

        SmallRyeConfig config = buildConfig(props);

        Optional<Integer> present = config.getOptionalValue("present.prop", Integer.class);
        assertTrue(present.isPresent());
        assertEquals(Integer.valueOf(123), present.get());

        Optional<Integer> missing = config.getOptionalValue("missing.prop", Integer.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testGetOptionalValuesList() {
        Map<String, String> props = new HashMap<>();
        props.put("optlist[0]", "x");
        props.put("optlist[1]", "y");

        SmallRyeConfig config = buildConfig(props);

        Optional<List<String>> optList = config.getOptionalValues("optlist", String.class);
        assertTrue(optList.isPresent());
        assertEquals(Arrays.asList("x", "y"), optList.get());

        Optional<List<String>> missing = config.getOptionalValues("missinglist", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testGetRawValue() {
        Map<String, String> props = new HashMap<>();
        props.put("raw.prop", "rawValue");

        SmallRyeConfig config = buildConfig(props);

        assertEquals("rawValue", config.getRawValue("raw.prop"));
        assertNull(config.getRawValue("nonexistent"));
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> props = new HashMap<>();
        props.put("present.prop", "something");
        props.put("empty.prop", "");

        SmallRyeConfig config = buildConfig(props);

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("empty.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Map<String, String> props = new HashMap<>();
        props.put("a", "1");
        props.put("b", "2");

        SmallRyeConfig config = buildConfig(props);

        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);
        assertTrue(nameSet.containsAll(Arrays.asList("a", "b")));

        // latest should be identical because the config is immutable after construction
        Iterable<String> latest = config.getLatestPropertyNames();
        Set<String> latestSet = new HashSet<>();
        latest.forEach(latestSet::add);
        assertEquals(nameSet, latestSet);
    }

    @Test
    public void testConvertUtilityMethod() {
        Map<String, String> props = Collections.emptyMap();
        SmallRyeConfig config = buildConfig(props);

        Integer value = config.convert("456", Integer.class);
        assertEquals(Integer.valueOf(456), value);

        // null input should return null
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testArrayConversion() {
        Map<String, String> props = new HashMap<>();
        props.put("arr[0]", "foo");
        props.put("arr[1]", "bar");
        props.put("arr[2]", "baz");

        SmallRyeConfig config = buildConfig(props);

        String[] array = config.getValue("arr", String[].class);
        assertArrayEquals(new String[]{"foo", "bar", "baz"}, array);
    }

    @Test
    public void testGetValuesMapWithIndexedKeys() {
        Map<String, String> props = new HashMap<>();
        // map indexed syntax: map.key[0]=v0, map.key[1]=v1
        props.put("imap.key[0]", "v0");
        props.put("imap.key[1]", "v1");
        props.put("imap.other[0]", "x0");

        SmallRyeConfig config = buildConfig(props);

        Map<String, List<String>> map = config.getValues("imap", String.class, String.class, ArrayList::new);
        assertEquals(2, map.size());
        assertEquals(Arrays.asList("v0", "v1"), map.get("key"));
        assertEquals(Collections.singletonList("x0"), map.get("other"));
    }

    @Test
    public void testGetValuesLegacyMapFallback() {
        // When no direct sub‑properties exist, the legacy MapConverter should be used.
        Map<String, String> props = new HashMap<>();
        props.put("legacyMap", "k1=v1,k2=v2");

        SmallRyeConfig config = buildConfig(props);

        // The legacy fallback uses a comma‑separated string; we verify that the conversion does not throw.
        Map<String, String> map = config.getValues("legacyMap", String.class, String.class);
        // The exact content depends on the legacy converter – we only assert that a map is returned.
        assertNotNull(map);
    }

    @Test
    public void testGetConfigValueFallback() {
        Map<String, String> props = new HashMap<>();
        props.put("some.prop", "value");

        SmallRyeConfig config = buildConfig(props);

        ConfigValue cv = config.getConfigValue("some.prop");
        assertEquals("some.prop", cv.getName());
        assertEquals("value", cv.getValue());

        // Non‑existent property should return a ConfigValue with a null value
        ConfigValue missing = config.getConfigValue("missing.prop");
        assertEquals("missing.prop", missing.getName());
        assertNull(missing.getValue());
    }

    @Test
    public void testGetConverterAndRequireConverter() {
        Map<String, String> props = Collections.emptyMap();
        SmallRyeConfig config = buildConfig(props);

        // Integer converter is built‑in
        assertNotNull(config.getConverter(Integer.class).orElse(null));
        assertEquals(Integer.class, config.requireConverter(Integer.class).getClass().getEnclosingClass());

        // Requesting a non‑existent converter should throw
        try {
            config.requireConverter(UUID.class);
            fail("Expected IllegalArgumentException for unknown converter");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }

    @Test
    public void testUnwrap() {
        Map<String, String> props = Collections.emptyMap();
        SmallRyeConfig config = buildConfig(props);

        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        try {
            config.unwrap(String.class);
            fail("Expected IllegalStateException for unsupported unwrap type");
        } catch (IllegalStateException e) {
            // expected
        }
    }
}
