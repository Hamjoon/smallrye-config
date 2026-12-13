package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.ConfigValue;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    /**
     * Helper method to create a {@link SmallRyeConfig} that contains only the supplied
     * default values. All automatic sources and discovered components are disabled
     * to keep the environment deterministic.
     */
    private SmallRyeConfig buildConfig(Map<String, String> defaults) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults)
                // disable everything that could bring external data
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredCustomizers(false);
        return (SmallRyeConfig) builder.build();
    }

    @Test
    public void testGetValue_StringPresent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "hello");
        SmallRyeConfig config = buildConfig(defaults);

        String value = config.getValue("my.prop", String.class);
        assertEquals("hello", value);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValue_MissingPropertyThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        // should throw NoSuchElementException because the property does not exist
        config.getValue("missing.prop", String.class);
    }

    @Test
    public void testGetOptionalValue_MissingPropertyReturnsEmpty() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<String> opt = config.getOptionalValue("missing.prop", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetValues_ListFromIndexedProperties() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.list[0]", "first");
        defaults.put("my.list[1]", "second");
        defaults.put("my.list[2]", "third");
        SmallRyeConfig config = buildConfig(defaults);

        List<String> values = config.getValues("my.list", String.class);
        assertEquals(Arrays.asList("first", "second", "third"), values);
    }

    @Test
    public void testGetIndexedPropertiesIndexes() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("array[5]", "v5");
        defaults.put("array[2]", "v2");
        defaults.put("array[10]", "v10");
        SmallRyeConfig config = buildConfig(defaults);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("array");
        assertEquals(Arrays.asList(2, 5, 10), indexes);
    }

    @Test
    public void testGetMapKeys_DirectSubProperties() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("parent.child1", "c1");
        defaults.put("parent.child2", "c2");
        defaults.put("parent.child3", "c3");
        SmallRyeConfig config = buildConfig(defaults);

        Map<String, String> mapKeys = config.getMapKeys("parent");
        assertEquals(3, mapKeys.size());
        assertTrue(mapKeys.containsKey("child1"));
        assertTrue(mapKeys.containsKey("child2"));
        assertTrue(mapKeys.containsKey("child3"));
        assertEquals("parent.child1", mapKeys.get("child1"));
        assertEquals("parent.child2", mapKeys.get("child2"));
        assertEquals("parent.child3", mapKeys.get("child3"));
    }

    @Test
    public void testIsPropertyPresent_TrueAndFalse() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("present.prop", "value");
        defaults.put("empty.prop", "");
        SmallRyeConfig config = buildConfig(defaults);

        assertTrue(config.isPropertyPresent("present.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
        // empty string is considered not present per the implementation
        assertFalse(config.isPropertyPresent("empty.prop"));
    }

    @Test
    public void testGetRawValue() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("raw.prop", "rawValue");
        SmallRyeConfig config = buildConfig(defaults);

        String raw = config.getRawValue("raw.prop");
        assertEquals("rawValue", raw);
        assertNull(config.getRawValue("nonexistent"));
    }

    @Test
    public void testGetConverter_ExistingAndMissing() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());

        // Built‑in Integer converter must be present
        Converter<Integer> intConv = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Missing Integer converter"));
        assertNotNull(intConv);

        // A converter for a type that does not exist should be empty
        assertFalse(config.getConverter(UUID.class).isPresent());
    }

    @Test
    public void testUnwrap_Config() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalStateException.class)
    public void testUnwrap_UnsupportedTypeThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.unwrap(String.class);
    }

    @Test
    public void testConvert_UtilityMethod() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetValue_WithFailingConverterThrows() {
        // Register a converter that deliberately throws IllegalArgumentException for the value "bad"
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValue("bad.prop", "bad")
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .setAddDefaultInterceptors(false)
                .setAddDiscoveredCustomizers(false);
        builder.withConverter(String.class, 100, new Converter<String>() {
            @Override
            public String convert(String value) {
                if ("bad".equals(value)) {
                    throw new IllegalArgumentException("bad value not allowed");
                }
                return value;
            }
        });
        SmallRyeConfig config = (SmallRyeConfig) builder.build();

        // This should trigger the IllegalArgumentException wrapped by ConfigMessages
        config.getValue("bad.prop", String.class);
    }

    @Test
    public void testGetValues_MapFromDirectSubProperties() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("map.keyA", "valA");
        defaults.put("map.keyB", "valB");
        SmallRyeConfig config = buildConfig(defaults);

        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("valA", map.get("keyA"));
        assertEquals("valB", map.get("keyB"));
    }

    @Test
    public void testGetValues_MapFromIndexedKeys() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("indexedMap[0].k1", "v1");
        defaults.put("indexedMap[0].k2", "v2");
        defaults.put("indexedMap[1].k1", "v3");
        defaults.put("indexedMap[1].k2", "v4");
        SmallRyeConfig config = buildConfig(defaults);

        // The map keys are "0" and "1" (the index part) and each value is itself a map
        Map<String, Map<String, String>> result = config.getValues(
                "indexedMap",
                String.class,
                String.class,
                HashMap::new,
                HashMap::new);

        assertEquals(2, result.size());
        assertEquals("v1", result.get("0").get("k1"));
        assertEquals("v2", result.get("0").get("k2"));
        assertEquals("v3", result.get("1").get("k1"));
        assertEquals("v4", result.get("1").get("k2"));
    }

    @Test
    public void testGetOptionalValues_MapWhenPresent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("opt.map.key", "value");
        SmallRyeConfig config = buildConfig(defaults);

        Optional<Map<String, String>> optMap = config.getOptionalValues("opt.map", String.class, String.class);
        assertTrue(optMap.isPresent());
        assertEquals("value", optMap.get().get("key"));
    }

    @Test
    public void testGetOptionalValues_MapWhenMissingReturnsEmpty() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<Map<String, String>> optMap = config.getOptionalValues("nonexistent", String.class, String.class);
        assertFalse(optMap.isPresent());
    }
}
