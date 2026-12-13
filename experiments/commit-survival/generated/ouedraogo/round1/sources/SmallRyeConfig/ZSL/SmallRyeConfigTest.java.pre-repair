package io.smallrye.config;

import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * Helper {@link ConfigSource} that simply returns the values from a supplied {@link Map}.
     */
    private static class MapConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        MapConfigSource(String name, int ordinal, Map<String, String> properties) {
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
    }

    /**
     * Build a {@link SmallRyeConfig} that contains only the supplied properties.
     */
    private SmallRyeConfig buildConfig(Map<String, String> defaults) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false);
        // add a simple source that will contain the defaults
        builder.withSources(new MapConfigSource("test-source", 0, defaults));
        return builder.build();
    }

    @Test
    public void testIndexedPropertiesDetection() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.list[0]", "first");
        defaults.put("my.list[2]", "third");
        defaults.put("my.list[1]", "second");
        SmallRyeConfig config = buildConfig(defaults);

        List<String> indexed = config.getIndexedProperties("my.list");
        assertEquals(Arrays.asList("my.list[0]", "my.list[1]", "my.list[2]"), indexed);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("my.list");
        assertEquals(Arrays.asList(0, 1, 2), indexes);
    }

    @Test
    public void testGetValuesIndexedFallback() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.values[0]", "10");
        defaults.put("my.values[1]", "20");
        defaults.put("my.values[2]", "30");
        SmallRyeConfig config = buildConfig(defaults);

        List<Integer> values = config.getValues("my.values", Integer.class);
        assertEquals(Arrays.asList(10, 20, 30), values);
    }

    @Test
    public void testMapKeysAndMapValues() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.map.keyA", "1");
        defaults.put("my.map.keyB", "2");
        defaults.put("my.map.keyC", "3");
        SmallRyeConfig config = buildConfig(defaults);

        // verify map keys extraction
        Map<String, String> mapKeys = config.getMapKeys("my.map");
        assertEquals(3, mapKeys.size());
        assertTrue(mapKeys.containsKey("keyA"));
        assertTrue(mapKeys.containsKey("keyB"));
        assertTrue(mapKeys.containsKey("keyC"));

        // verify map values conversion
        Map<String, Integer> map = config.getValues("my.map", String.class, Integer.class);
        assertEquals(Integer.valueOf(1), map.get("keyA"));
        assertEquals(Integer.valueOf(2), map.get("keyB"));
        assertEquals(Integer.valueOf(3), map.get("keyC"));
    }

    @Test
    public void testOptionalValuePresentAndAbsent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("present", "hello");
        SmallRyeConfig config = buildConfig(defaults);

        // present
        Optional<String> opt = config.getOptionalValue("present", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());

        // absent
        Optional<Integer> missing = config.getOptionalValue("missing", Integer.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testOptionalValuesCollectionFallback() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("list[0]", "a");
        defaults.put("list[1]", "b");
        SmallRyeConfig config = buildConfig(defaults);

        Optional<List<String>> optional = config.getOptionalValues("list", String.class);
        assertTrue(optional.isPresent());
        assertEquals(Arrays.asList("a", "b"), optional.get());
    }

    @Test
    public void testGetValueConversionAndErrors() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("num", "123");
        defaults.put("bad", "not-an-int");
        SmallRyeConfig config = buildConfig(defaults);

        // correct conversion
        Integer num = config.getValue("num", Integer.class);
        assertEquals(Integer.valueOf(123), num);

        // conversion error -> IllegalArgumentException wrapped by ConfigMessages
        try {
            config.getValue("bad", Integer.class);
            fail("Expected IllegalArgumentException due to conversion failure");
        } catch (IllegalArgumentException e) {
            // message comes from ConfigMessages.msg.converterException(...)
            assertTrue(e.getMessage().contains("bad"));
        }

        // missing property -> NoSuchElementException
        try {
            config.getValue("missing", String.class);
            fail("Expected NoSuchElementException for missing property");
        } catch (NoSuchElementException e) {
            assertTrue(e.getMessage().contains("missing"));
        }
    }

    @Test
    public void testRawValueAndConfigValueRetrieval() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("raw", "rawValue");
        SmallRyeConfig config = buildConfig(defaults);

        String raw = config.getRawValue("raw");
        assertEquals("rawValue", raw);

        ConfigValue cv = config.getConfigValue("raw");
        assertEquals("raw", cv.getName());
        assertEquals("rawValue", cv.getValue());
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("present", "yes");
        SmallRyeConfig config = buildConfig(defaults);

        assertTrue(config.isPropertyPresent("present"));
        assertFalse(config.isPropertyPresent("absent"));
    }

    @Test
    public void testUnwrapAndConverterLookup() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // unwrap to Config should succeed
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);

        // unknown converter should raise an IllegalArgumentException from ConfigMessages
        try {
            config.requireConverter(UUID.class);
            fail("Expected IllegalArgumentException for missing converter");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("noRegisteredConverter"));
        }
    }

    @Test
    public void testGetConfigSourcesAndSpecificSource() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("a", "1");
        SmallRyeConfig config = buildConfig(defaults);

        Iterable<ConfigSource> sources = config.getConfigSources();
        assertNotNull(sources);
        int count = 0;
        for (ConfigSource cs : sources) {
            count++;
            assertEquals("test-source", cs.getName());
        }
        assertEquals(1, count);

        Optional<ConfigSource> maybe = config.getConfigSource("test-source");
        assertTrue(maybe.isPresent());
        assertEquals("test-source", maybe.get().getName());

        Optional<ConfigSource> missing = config.getConfigSource("does-not-exist");
        assertFalse(missing.isPresent());
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        Integer i = config.convert("42", Integer.class);
        assertEquals(Integer.valueOf(42), i);

        assertNull(config.convert(null, String.class));
    }

    @Test
    public void testGetProfilesAndDefaultValuesSource() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false);
        builder.withSources(new MapConfigSource("my-src", 0, Collections.emptyMap()));
        SmallRyeConfig config = builder.build();

        // No profile interceptor was added, so the profile list should be empty
        assertTrue(config.getProfiles().isEmpty());

        // The default values source is the one added by the builder internally
        ConfigSource defaultValues = config.getDefaultValues();
        assertNotNull(defaultValues);
        // The name of the default values source is defined by the library (usually "Default Values")
        // We only assert that it is a ConfigSource instance.
        assertTrue(defaultValues instanceof ConfigSource);
    }
}
