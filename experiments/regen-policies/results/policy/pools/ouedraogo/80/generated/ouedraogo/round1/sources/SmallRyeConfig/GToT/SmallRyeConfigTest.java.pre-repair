package io.smallrye.config;

import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Before;
import org.junit.Test;

import java.io.Serializable;
import java.util.*;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    private SmallRyeConfig config;

    /**
     * Simple {@link ConfigSource} implementation used for the tests.
     */
    private static class SimpleConfigSource implements ConfigSource, Serializable {
        private final Map<String, String> properties;
        private final String name;
        private final int ordinal;

        SimpleConfigSource(Map<String, String> properties, String name, int ordinal) {
            this.properties = new HashMap<>(properties);
            this.name = name;
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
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

    @Before
    public void setUp() {
        // Build a config with a single SimpleConfigSource containing a variety of test properties
        Map<String, String> props = new HashMap<>();
        // Simple scalar values
        props.put("int.prop", "42");
        props.put("string.prop", "hello");
        props.put("empty.prop", "");                 // empty value – used to test empty‑string handling
        // Indexed collection (list[0], list[1] …)
        props.put("list[0]", "a");
        props.put("list[1]", "b");
        props.put("list[2]", "c");
        // Map style properties (map.key = value)
        props.put("map.key1", "v1");
        props.put("map.key2", "v2");
        // Property with a profile prefix – we do not enable profiles, but it ensures that
        // matchPropertiesWithEnv does not interfere with our simple source.
        props.put("profile.prop", "profileValue");

        SimpleConfigSource source = new SimpleConfigSource(props, "test-source", 100);

        // Build the SmallRyeConfig instance. All default/discovered sources and converters are disabled
        // so that only our SimpleConfigSource participates in the configuration.
        config = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(source)
                .build();
    }

    /* ---------------------------------------------------------------------- */
    /*  Public method list (extracted from SmallRyeConfig)                    */
    /* ---------------------------------------------------------------------- */
    //  <T> List<T> getValues(String name, Class<T> propertyType)
    //  <T, C extends Collection<T>> C getValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    //  <T, C extends Collection<T>> C getValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    //  <T, C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    //  List<String> getIndexedProperties(String property)
    //  List<Integer> getIndexedPropertiesIndexes(String property)
    //  <K, V> Map<K, V> getValues(String name, Class<K> keyClass, Class<V> valueClass)
    //  <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    //  <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
    //  <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    //  <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
    //  Map<String, String> getMapKeys(String name)
    //  Map<String, String> getMapIndexedKeys(String name)
    //  <T> T getValue(String name, Class<T> aClass)
    //  <T> T getValue(String name, Converter<T> converter)
    //  <T> T convertValue(ConfigValue configValue, Converter<T> converter)
    //  ConfigValue getConfigValue(String name)
    //  String getRawValue(String name)
    //  <T> Optional<T> getOptionalValue(String name, Class<T> aClass)
    //  <T> Optional<T> getOptionalValue(String name, Converter<T> converter)
    //  <T> Optional<List<T>> getOptionalValues(String propertyName, Class<T> propertyType)
    //  <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    //  <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    //  <T, C extends Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    //  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass)
    //  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    //  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
    //  <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    //  <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
    //  Map<Class<?>, Map<String, ConfigMappingObject>> getMappings()
    //  <T> T getConfigMapping(Class<T> type)
    //  <T> T getConfigMapping(Class<T> type, String prefix)
    //  Iterable<String> getPropertyNames()
    //  Iterable<String> getLatestPropertyNames()
    //  boolean isPropertyPresent(String name)
    //  Iterable<ConfigSource> getConfigSources()
    //  Iterable<ConfigSource> getConfigSources(Class<?> type)
    //  Optional<ConfigSource> getConfigSource(String name)
    //  DefaultValuesConfigSource getDefaultValues()
    //  <T> T convert(String value, Class<T> asType)
    //  <T> Optional<T> getOptionalValue(String name, Converter<T> converter)   // already listed
    //  <T> Converter<T> requireConverter(Class<T> asType)
    //  <T> Converter<T> getConverterOrNull(Class<T> asType)
    //  <T> T unwrap(Class<T> type)

    /* ---------------------------------------------------------------------- */
    /*  Basic functionality tests                                            */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetValue_scalarConversion() {
        Integer intValue = config.getValue("int.prop", Integer.class);
        assertEquals(Integer.valueOf(42), intValue);

        String strValue = config.getValue("string.prop", String.class);
        assertEquals("hello", strValue);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValue_missingPropertyThrows() {
        config.getValue("non.existent", String.class);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValue_emptyStringThrows() {
        // The property exists but its value is the empty string – the spec requires a NoSuchElementException
        config.getValue("empty.prop", String.class);
    }

    @Test
    public void testGetOptionalValue_presentAndMissing() {
        Optional<Integer> present = config.getOptionalValue("int.prop", Integer.class);
        assertTrue(present.isPresent());
        assertEquals(Integer.valueOf(42), present.get());

        Optional<String> missing = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testGetRawValue() {
        assertEquals("42", config.getRawValue("int.prop"));
        assertNull(config.getRawValue("unknown.prop"));
    }

    @Test
    public void testIsPropertyPresent() {
        assertTrue(config.isPropertyPresent("int.prop"));
        assertFalse(config.isPropertyPresent("missing.prop"));
        // Empty string is considered not present
        assertFalse(config.isPropertyPresent("empty.prop"));
    }

    @Test
    public void testGetValues_collection() {
        List<String> list = config.getValues("list", String.class);
        assertThat(list, contains("a", "b", "c"));
    }

    @Test
    public void testGetIndexedProperties_andIndexes() {
        List<String> indexed = config.getIndexedProperties("list");
        assertThat(indexed, contains("list[0]", "list[1]", "list[2]"));

        List<Integer> indexes = config.getIndexedPropertiesIndexes("list");
        assertThat(indexes, contains(0, 1, 2));
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetIndexedValues_missingProperty() {
        // No indexed properties for this name – should raise NoSuchElementException
        config.getIndexedValues("nonexistent", Converters.STRING_CONVERTER, ArrayList::new);
    }

    @Test
    public void testGetMapKeys() {
        Map<String, String> mapKeys = config.getMapKeys("map");
        assertEquals(2, mapKeys.size());
        assertTrue(mapKeys.containsKey("key1"));
        assertTrue(mapKeys.containsKey("key2"));
        assertEquals("map.key1", mapKeys.get("key1"));
        assertEquals("map.key2", mapKeys.get("key2"));
    }

    @Test
    public void testGetValues_map() {
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    @Test
    public void testConvertUtilityMethod() {
        // Direct conversion without going through the Config API
        Integer converted = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), converted);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testGetConfigSources_andNames() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        List<String> names = new ArrayList<>();
        for (ConfigSource cs : sources) {
            names.add(cs.getName());
        }
        assertThat(names, contains("test-source"));
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Set<String> names = new HashSet<>();
        for (String n : config.getPropertyNames()) {
            names.add(n);
        }
        // Verify a few known property names are present
        assertTrue(names.contains("int.prop"));
        assertTrue(names.contains("list[0]"));
        assertTrue(names.contains("map.key1"));

        // latest should be identical in this simple scenario
        Set<String> latest = new HashSet<>();
        for (String n : config.getLatestPropertyNames()) {
            latest.add(n);
        }
        assertEquals(names, latest);
    }

    /* ---------------------------------------------------------------------- */
    /*  Edge‑case & exception handling tests                                 */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testConvertValue_invalidNumberThrowsIllegalArgumentException() {
        // Set a property with a non‑numeric value and request an Integer conversion.
        // The underlying converter throws IllegalArgumentException which is wrapped by ConfigMessages.
        ConfigValue cv = ConfigValue.builder().withName("bad.int").withValue("not-a-number").build();

        try {
            config.convertValue(cv, Converters.INTEGER_CONVERTER);
            fail("Expected IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            // The message should contain the original value
            assertThat(e.getMessage(), containsString("not-a-number"));
        }
    }

    @Test
    public void testConvertValue_converterReturnsNull() {
        // Create a dummy converter that always returns null.
        Converter<String> nullConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return null;
            }
        };
        ConfigValue cv = ConfigValue.builder().withName("null.conv").withValue("something").build();

        try {
            config.convertValue(cv, nullConverter);
            fail("Expected NoSuchElementException because converter returned null");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("null.conv"));
        }
    }

    @Test
    public void testGetOptionalValues_collectionWhenIndexedOnly() {
        // No direct property "list" exists, but indexed ones do.
        Optional<List<String>> optional = config.getOptionalValues("list", String.class);
        assertTrue(optional.isPresent());
        assertThat(optional.get(), contains("a", "b", "c"));
    }

    @Test
    public void testGetOptionalValues_collectionEmptyWhenNoIndexed() {
        Optional<List<String>> optional = config.getOptionalValues("no.such.list", String.class);
        assertFalse(optional.isPresent());
    }

    @Test
    public void testGetOptionalValues_mapWhenDirectMissingButIndexedPresent() {
        // Direct map keys are missing, but indexed map keys exist (e.g., map[0].key)
        // We'll add such properties for this test only.
        Map<String, String> extra = new HashMap<>();
        extra.put("indexedMap[0].key", "k0");
        extra.put("indexedMap[0].value", "v0");
        extra.put("indexedMap[1].key", "k1");
        extra.put("indexedMap[1].value", "v1");

        SimpleConfigSource extraSource = new SimpleConfigSource(extra, "extra-source", 200);
        SmallRyeConfig cfgWithIndexedMap = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(extraSource)
                .build();

        Optional<Map<String, String>> optionalMap = cfgWithIndexedMap.getOptionalValues("indexedMap", String.class, String.class);
        assertTrue(optionalMap.isPresent());
        Map<String, String> map = optionalMap.get();
        assertEquals(2, map.size());
        assertEquals("v0", map.get("k0"));
        assertEquals("v1", map.get("k1"));
    }

    @Test
    public void testUnwrapConfig() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testRequireConverter_unknownType() {
        // There is no built‑in converter for java.time.LocalDate in this version of SmallRyeConfig.
        config.requireConverter(java.time.LocalDate.class);
    }

    @Test
    public void testGetConfigMapping_unknownMappingThrows() {
        // No mapping has been built – any call should result in a mapping‑not‑found exception.
        try {
            config.getConfigMapping(String.class);
            fail("Expected NoSuchElementException for unknown mapping");
        } catch (NoSuchElementException e) {
            assertThat(e.getMessage(), containsString("java.lang.String"));
        }
    }
}
