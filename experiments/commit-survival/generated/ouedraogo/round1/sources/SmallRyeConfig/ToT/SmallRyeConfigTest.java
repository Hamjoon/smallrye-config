package io.smallrye.config;

import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    private SmallRyeConfig config;

    @Before
    public void setUp() {
        // Build a deterministic configuration with only default values (no external sources, no discovered converters)
        Map<String, String> defaults = new HashMap<>();
        defaults.put("simple.int", "42");
        defaults.put("list[0]", "alpha");
        defaults.put("list[1]", "beta");
        defaults.put("map.key1", "value1");
        defaults.put("map.key2", "value2");
        defaults.put("indexed[0]", "zero");
        defaults.put("indexed[2]", "two"); // note missing index 1 to test gaps

        // Custom converter that always throws IllegalArgumentException – used to test exception handling
        Converter<Integer> badIntConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                throw new IllegalArgumentException("bad conversion");
            }
        };

        config = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDefaultInterceptors(false)
                .withDefaultValues(defaults)
                .withConverter(Integer.class, 0, badIntConverter) // registers the bad converter
                .build();
    }

    // -------------------------------------------------------------------------
    // Basic value retrieval
    // -------------------------------------------------------------------------

    @Test
    public void testGetValueSimple() {
        Integer value = config.getValue("simple.int", Integer.class);
        assertEquals(Integer.valueOf(42), value);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValueMissingThrows() {
        config.getValue("non.existent", String.class);
    }

    @Test
    public void testGetOptionalValueMissing() {
        Optional<String> opt = config.getOptionalValue("non.existent", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetOptionalValuePresent() {
        Optional<Integer> opt = config.getOptionalValue("simple.int", Integer.class);
        assertTrue(opt.isPresent());
        assertEquals(Integer.valueOf(42), opt.get());
    }

    // -------------------------------------------------------------------------
    // Collection handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetValuesCollection() {
        List<String> list = config.getValues("list", String.class, ArrayList::new);
        assertEquals(Arrays.asList("alpha", "beta"), list);
    }

    @Test
    public void testGetIndexedProperties() {
        List<String> indexed = config.getIndexedProperties("indexed");
        assertEquals(Arrays.asList("indexed[0]", "indexed[2]"), indexed);
    }

    @Test
    public void testGetIndexedPropertiesIndexes() {
        List<Integer> indexes = config.getIndexedPropertiesIndexes("indexed");
        assertEquals(Arrays.asList(0, 2), indexes);
    }

    @Test
    public void testGetOptionalValuesCollectionPresent() {
        Optional<List<String>> opt = config.getOptionalValues("list", String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        assertEquals(Arrays.asList("alpha", "beta"), opt.get());
    }

    @Test
    public void testGetOptionalValuesCollectionFallbackToIndexed() {
        // No direct property "fallback", but indexed ones exist
        Optional<List<String>> opt = config.getOptionalValues("indexed", String.class, ArrayList::new);
        assertTrue(opt.isPresent());
        // The collection should contain the values in index order (0 then 2)
        assertEquals(Arrays.asList("zero", "two"), opt.get());
    }

    @Test
    public void testGetOptionalValuesCollectionEmptyWhenNoValues() {
        Optional<List<String>> opt = config.getOptionalValues("missing", String.class, ArrayList::new);
        assertFalse(opt.isPresent());
    }

    // -------------------------------------------------------------------------
    // Map handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetValuesMap() {
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    @Test
    public void testGetOptionalValuesMapPresent() {
        Optional<Map<String, String>> opt = config.getOptionalValues("map", String.class, String.class);
        assertTrue(opt.isPresent());
        Map<String, String> map = opt.get();
        assertEquals("value1", map.get("key1"));
        assertEquals("value2", map.get("key2"));
    }

    @Test
    public void testGetOptionalValuesMapEmptyWhenMissing() {
        Optional<Map<String, String>> opt = config.getOptionalValues("nonexistent", String.class, String.class);
        assertFalse(opt.isPresent());
    }

    // -------------------------------------------------------------------------
    // Error handling in conversion
    // -------------------------------------------------------------------------

    @Test(expected = ConfigMessages.msg.converterException(
            new IllegalArgumentException("bad conversion"),
            "simple.int",
            "42",
            "bad conversion").getClass())
    public void testConversionExceptionPropagates() {
        // The builder registered a bad converter for Integer, so this call should trigger the exception path
        config.getValue("simple.int", Integer.class);
    }

    // -------------------------------------------------------------------------
    // Utility methods
    // -------------------------------------------------------------------------

    @Test
    public void testIsPropertyPresentTrue() {
        assertTrue(config.isPropertyPresent("simple.int"));
    }

    @Test
    public void testIsPropertyPresentFalse() {
        assertFalse(config.isPropertyPresent("does.not.exist"));
    }

    @Test
    public void testGetRawValue() {
        assertEquals("42", config.getRawValue("simple.int"));
        assertNull(config.getRawValue("missing"));
    }

    @Test
    public void testGetConfigValue() {
        ConfigValue cv = config.getConfigValue("simple.int");
        assertEquals("simple.int", cv.getName());
        assertEquals("42", cv.getValue());
    }

    @Test
    public void testGetProfilesEmpty() {
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
    }

    @Test
    public void testGetConfigSourcesNotEmpty() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        assertNotNull(sources);
        // At least the default values source should be present
        boolean foundDefault = false;
        for (ConfigSource cs : sources) {
            if (cs instanceof DefaultValuesConfigSource) {
                foundDefault = true;
                break;
            }
        }
        assertTrue(foundDefault);
    }

    @Test
    public void testUnwrap() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = ConfigMessages.msg.getTypeNotSupportedForUnwrapping(String.class).getClass())
    public void testUnwrapUnsupportedType() {
        config.unwrap(String.class);
    }

    // -------------------------------------------------------------------------
    // Converter lookup tests
    // -------------------------------------------------------------------------

    @Test
    public void testGetConverterPrimitive() {
        // Primitive int should resolve to Integer converter
        Converter<Integer> intConv = config.requireConverter(int.class);
        assertNotNull(intConv);
        assertEquals(Integer.valueOf(7), intConv.convert("7"));
    }

    @Test
    public void testGetOptionalConverterCaching() {
        // First call creates the optional converter, second call should retrieve the same instance
        Converter<Optional<Integer>> optConv1 = config.getOptionalConverter(Integer.class);
        Converter<Optional<Integer>> optConv2 = config.getOptionalConverter(Integer.class);
        assertSame(optConv1, optConv2);
    }

    @Test
    public void testGetConverterOrNullForUnknown() {
        // No converter registered for a custom type; should return null
        class Dummy {}
        Converter<Dummy> conv = config.getConverterOrNull(Dummy.class);
        assertNull(conv);
    }

    // -------------------------------------------------------------------------
    // Map indexed collection handling
    // -------------------------------------------------------------------------

    @Test
    public void testGetValuesMapWithCollection() {
        // Build a map where each key maps to a collection of values
        config = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDefaultInterceptors(false)
                .withDefaultValue("cmap.key[0]", "v0")
                .withDefaultValue("cmap.key[1]", "v1")
                .withDefaultValue("cmap.other[0]", "x0")
                .build();

        Map<String, List<String>> map = config.getValues("cmap",
                String.class,
                String.class,
                ArrayList::new);
        assertEquals(2, map.size());
        assertEquals(Arrays.asList("v0", "v1"), map.get("key"));
        assertEquals(Collections.singletonList("x0"), map.get("other"));
    }

    // -------------------------------------------------------------------------
    // getMapKeys and getMapIndexedKeys correctness
    // -------------------------------------------------------------------------

    @Test
    public void testGetMapKeys() {
        Map<String, String> keys = config.getMapKeys("map");
        assertEquals(2, keys.size());
        assertTrue(keys.containsKey("key1"));
        assertTrue(keys.containsKey("key2"));
        assertEquals("map.key1", keys.get("key1"));
        assertEquals("map.key2", keys.get("key2"));
    }

    @Test
    public void testGetMapIndexedKeys() {
        // Using the "list" indexed properties
        Map<String, String> indexedKeys = config.getMapIndexedKeys("list");
        assertEquals(2, indexedKeys.size());
        assertTrue(indexedKeys.containsKey("0"));
        assertTrue(indexedKeys.containsKey("1"));
        assertEquals("list[0]", indexedKeys.get("0"));
        assertEquals("list[1]", indexedKeys.get("1"));
    }
}
