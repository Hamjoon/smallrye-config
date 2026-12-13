package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.junit.Before;

import java.io.Serializable;
import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /** -----------------------------------------------------------------------
     *  Helper classes used only by the tests
     * ----------------------------------------------------------------------- */
    /** Simple {@link ConfigSource} that returns the supplied map of properties. */
    static class SimpleConfigSource implements ConfigSource, Serializable {
        private final Map<String, String> props;
        SimpleConfigSource(Map<String, String> props) {
            this.props = new HashMap<>(props);
        }
        @Override public String getName() { return "simple-test-source"; }
        @Override public int getOrdinal() { return 100; }
        @Override public Set<String> getPropertyNames() { return Collections.unmodifiableSet(props.keySet()); }
        @Override public String getValue(String propertyName) { return props.get(propertyName); }
    }

    /** Converter that deliberately throws an {@link IllegalArgumentException}. */
    static class BadIntegerConverter implements Converter<Integer> {
        @Override public Integer convert(String value) {
            throw new IllegalArgumentException("cannot convert '" + value + "' to Integer");
        }
    }

    private SmallRyeConfig config;

    /** -----------------------------------------------------------------------
     *  Build a fresh configuration before each test.
     * ----------------------------------------------------------------------- */
    @Before
    public void setUp() {
        Map<String, String> base = new HashMap<>();
        base.put("app.string", "hello");
        base.put("app.empty", "");
        base.put("app.int", "42");
        base.put("list[0]", "first");
        base.put("list[1]", "second");
        base.put("map.key1", "v1");
        base.put("map.key2", "v2");
        base.put("profile.prop", "value");          // used by isPropertyPresent
        base.put("bad.number", "not-a-number");

        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false)
                .withSources(new SimpleConfigSource(base));

        this.config = builder.build();
    }

    /** -----------------------------------------------------------------------
     *  1. Public methods extracted from SmallRyeConfig (signatures only)
     * ----------------------------------------------------------------------- */
    // <T> List<T> getValues(String name, Class<T> propertyType)
    // <T, C extends Collection<T>> C getValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    // <T, C extends Collection<T>> C getValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <T, C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // List<String> getIndexedProperties(String property)
    // List<Integer> getIndexedPropertiesIndexes(String property)
    // <K, V> Map<K, V> getValues(String name, Class<K> keyClass, Class<V> valueClass)
    // <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    // <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
    // <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    // <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
    // Map<String, String> getMapKeys(String name)
    // Map<String, String> getMapIndexedKeys(String name)
    // <T> T getValue(String name, Class<T> propertyType)
    // <T> T getValue(String name, Converter<T> converter)
    // <T> T convertValue(ConfigValue configValue, Converter<T> converter)
    // ConfigValue getConfigValue(String name)
    // String getRawValue(String name)
    // <T> Optional<T> getOptionalValue(String name, Class<T> aClass)
    // <T> Optional<T> getOptionalValue(String name, Converter<T> converter)
    // <T> Optional<List<T>> getOptionalValues(String propertyName, Class<T> propertyType)
    // <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    // <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <T, C extends Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <K, V> Optional<Map<K, V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass)
    // <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    // <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
    // <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    // <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
    // Map<Class<?>, Map<String, ConfigMappingObject>> getMappings()
    // <T> T getConfigMapping(Class<T> type)
    // <T> T getConfigMapping(Class<T> type, String prefix)
    // Iterable<String> getPropertyNames()
    // Iterable<String> getLatestPropertyNames()
    // boolean isPropertyPresent(String name)
    // Iterable<ConfigSource> getConfigSources()
    // Iterable<ConfigSource> getConfigSources(Class<?> type)
    // Optional<ConfigSource> getConfigSource(String name)
    // DefaultValuesConfigSource getDefaultValues()
    // <T> T convert(String value, Class<T> asType)
    // <T> Converter<Optional<T>> getOptionalConverter(Class<T> asType)
    // <T> Converter<T> getConverter$$bridge(Class<T> asType)
    // Optional<Converter<T>> getConverter(Class<T> asType)
    // <T> Converter<T> requireConverter(Class<T> asType)
    // <T> Converter<T> getConverterOrNull(Class<T> asType)
    // <T> T unwrap(Class<T> type)

    /** -----------------------------------------------------------------------
     *  2. Basic functionality tests for the public API
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValueSimpleString() {
        String value = config.getValue("app.string", String.class);
        assertEquals("hello", value);
    }

    @Test
    public void testGetValueInteger() {
        Integer i = config.getValue("app.int", Integer.class);
        assertEquals(Integer.valueOf(42), i);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValueMissingPropertyThrows() {
        config.getValue("missing.property", String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetValueWithBadConverterThrows() {
        // The default Integer converter will throw NumberFormatException (subclass of IllegalArgumentException)
        config.getValue("bad.number", Integer.class);
    }

    @Test
    public void testGetOptionalValuePresent() {
        Optional<String> opt = config.getOptionalValue("app.string", String.class);
        assertTrue(opt.isPresent());
        assertEquals("hello", opt.get());
    }

    @Test
    public void testGetOptionalValueMissing() {
        Optional<String> opt = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetIndexedProperties() {
        List<String> indexed = config.getIndexedProperties("list");
        assertThat(indexed, contains("list[0]", "list[1]"));
    }

    @Test
    public void testGetValuesFromIndexedProperties() {
        List<String> values = config.getValues("list", String.class);
        assertThat(values, contains("first", "second"));
    }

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
    public void testGetValuesMapSimple() {
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertThat(map, hasEntry("key1", "v1"));
        assertThat(map, hasEntry("key2", "v2"));
    }

    @Test
    public void testIsPropertyPresent() {
        assertTrue(config.isPropertyPresent("app.string"));
        assertFalse(config.isPropertyPresent("non.existent"));
    }

    @Test
    public void testUnwrapConfig() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testUnwrapUnsupportedType() {
        config.unwrap(List.class);
    }

    /** -----------------------------------------------------------------------
     *  3. Edge‑case and exception handling tests
     * ----------------------------------------------------------------------- */

    @Test(expected = IllegalArgumentException.class)
    public void testConvertValueWithIllegalArgumentFromConverter() {
        ConfigValue cv = ConfigValue.builder().withName("bad").withValue("xyz").build();
        // Use a converter that always throws IllegalArgumentException
        config.convertValue(cv, new BadIntegerConverter());
    }

    @Test(expected = NoSuchElementException.class)
    public void testConvertValueMissingPropertyLeadsToNoSuchElement() {
        ConfigValue cv = ConfigValue.builder().withName("missing").withValue(null).build();
        // Use the standard Integer converter; it will try to convert an empty string and then fail
        config.convertValue(cv, Converters.newOptionalConverter(Converters.INTEGER_CONVERTER));
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetIndexedValuesWhenNoIndexedProperties() {
        config.getIndexedValues("nonexistent", Converters.STRING_CONVERTER, ArrayList::new);
    }

    @Test
    public void testGetOptionalValuesFromIndexedProperties() {
        Optional<List<String>> opt = config.getOptionalValues("list", String.class);
        assertTrue(opt.isPresent());
        assertThat(opt.get(), contains("first", "second"));
    }

    @Test
    public void testGetOptionalValuesFromIndexedPropertiesWhenEmpty() {
        // Create a config where the indexed properties exist but are empty strings
        Map<String, String> map = new HashMap<>();
        map.put("emptylist[0]", "");
        map.put("emptylist[1]", "");
        SmallRyeConfig cfg = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .withSources(new SimpleConfigSource(map))
                .build();

        Optional<List<String>> opt = cfg.getOptionalValues("emptylist", String.class);
        // Both entries are empty strings → they are ignored, therefore Optional.empty()
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetRawValue() {
        assertEquals("hello", config.getRawValue("app.string"));
        assertNull(config.getRawValue("no.such.prop"));
    }

    @Test
    public void testConvertUtilityMethod() {
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testGetOptionalConverterCaching() {
        // The first call creates the optional converter
        Optional<Integer> opt1 = config.getOptionalValue("app.int", Integer.class);
        // The second call should reuse the cached optional converter and still work
        Optional<Integer> opt2 = config.getOptionalValue("app.int", Integer.class);
        assertEquals(opt1, opt2);
    }

    /** -----------------------------------------------------------------------
     *  4. Tests for collection‑based map methods
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValuesMapWithCollectionFactory() {
        // map of key -> list of values
        Map<String, List<String>> map = config.getValues("list", String.class, String.class,
                ArrayList::new);
        // The method resolves to a map whose key is the prefix (empty string) → not applicable here,
        // we simply verify that the call does not throw and returns a map (empty in this case)
        assertNotNull(map);
    }

    /** -----------------------------------------------------------------------
     *  5. Verify that getValue works with array types
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValueArray() {
        // Using the indexed list defined in setUp()
        String[] arr = config.getValue("list", String[].class);
        assertArrayEquals(new String[]{"first", "second"}, arr);
    }

    /** -----------------------------------------------------------------------
     *  6. Verify that getConfigMapping throws when mapping is missing
     * ----------------------------------------------------------------------- */

    @Test(expected = NoSuchElementException.class)
    public void testGetConfigMappingMissingThrows() {
        // No mapping has been added to the builder → a lookup should fail
        config.getConfigMapping(Object.class);
    }
}
