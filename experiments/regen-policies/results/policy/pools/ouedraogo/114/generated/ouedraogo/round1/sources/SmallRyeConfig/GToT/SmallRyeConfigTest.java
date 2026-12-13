package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.Converters;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceProvider;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfigTest {

    /**
     * Helper method to create a SmallRyeConfig with the supplied default values.
     */
    private SmallRyeConfig buildConfig(Map<String, String> defaults) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withDefaultValues(defaults);
        // Disable discovery to keep the configuration deterministic
        builder.setAddDiscoveredSources(false)
               .setAddDiscoveredConverters(false)
               .setAddDiscoveredInterceptors(false);
        return builder.build();
    }

    /* -----------------------------------------------------------------------
     * Public method list (extracted from SmallRyeConfig)
     * -----------------------------------------------------------------------
     *
     *  <T> List<T> getValues(String name, Class<T> propertyType)
     *  <T, C extends Collection<T>> C getValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
     *  <T, C extends Collection<T>> C getValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
     *  <T, C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
     *  List<String> getIndexedProperties(String property)
     *  List<Integer> getIndexedPropertiesIndexes(String property)
     *  <K, V> Map<K, V> getValues(String name, Class<K> keyClass, Class<V> valueClass)
     *  <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
     *  <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
     *  <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
     *  <K, V, C extends Collection<V>> Map<K, C> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter,
     *            IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
     *  Map<String, String> getMapKeys(String name)
     *  Map<String, String> getMapIndexedKeys(String name)
     *  <T> T getValue(String name, Class<T> propertyType)
     *  <T> T getValue(String name, Converter<T> converter)
     *  <T> T convertValue(ConfigValue configValue, Converter<T> converter)
     *  ConfigValue getConfigValue(String name)
     *  String getRawValue(String name)
     *  <T> Optional<T> getOptionalValue(String name, Class<T> aClass)
     *  <T> Optional<T> getOptionalValue(String name, Converter<T> converter)
     *  <T> Optional<List<T>> getOptionalValues(String propertyName, Class<T> propertyType)
     *  <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
     *  <T, C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
     *  <T, C extends Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
     *  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass)
     *  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
     *  <K, V> Optional<Map<K, V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory)
     *  <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
     *  <K, V, C extends Collection<V>> Optional<Map<K, C>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter,
     *            IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory)
     *  Map<Class<?>, Map<String, ConfigMappingObject>> getMappings()
     *  <T> T getConfigMapping(Class<T> type)
     *  <T> T getConfigMapping(Class<T> type, String prefix)
     *  Iterable<String> getPropertyNames()
     *  Iterable<String> getLatestPropertyNames()
     *  boolean isPropertyPresent(String name)
     *  Iterable<ConfigSource> getConfigSources()
     *  Iterable<ConfigSource> getConfigSources(Class<?> type)
     *  Optional<ConfigSource> getConfigSource(String name)
     *  DefaultValuesConfigSource getDefaultValues()
     *  <T> T convert(String value, Class<T> asType)
     *  <T> Optional<T> getOptionalValue(String name, Converter<T> converter)          // overload already listed
     *  <T> Converter<Optional<T>> getOptionalConverter(Class<T> asType)            // private
     *  <T> Converter<T> requireConverter(Class<T> asType)
     *  <T> Converter<T> getConverterOrNull(Class<T> asType)
     *  <T> T unwrap(Class<T> type)
     *  List<String> getProfiles()
     */

    /* -----------------------------------------------------------------------
     * Basic functionality tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValueSimpleString() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("greeting", "hello");
        SmallRyeConfig config = buildConfig(defaults);
        String value = config.getValue("greeting", String.class);
        assertEquals("hello", value);
    }

    @Test
    public void testGetValueArrayFromIndexedProperties() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("numbers[0]", "10");
        defaults.put("numbers[1]", "20");
        defaults.put("numbers[2]", "30");
        SmallRyeConfig config = buildConfig(defaults);
        int[] array = config.getValue("numbers", int[].class);
        assertArrayEquals(new int[]{10, 20, 30}, array);
    }

    @Test
    public void testGetValuesListOfStrings() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("mylist[0]", "alpha");
        defaults.put("mylist[1]", "beta");
        defaults.put("mylist[2]", "gamma");
        SmallRyeConfig config = buildConfig(defaults);
        List<String> list = config.getValues("mylist", String.class);
        assertThat(list, contains("alpha", "beta", "gamma"));
    }

    @Test
    public void testGetIndexedPropertiesIndexes() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("servers[0].host", "localhost");
        defaults.put("servers[1].host", "example.com");
        SmallRyeConfig config = buildConfig(defaults);
        List<Integer> indexes = config.getIndexedPropertiesIndexes("servers");
        assertThat(indexes, contains(0, 1));
    }

    @Test
    public void testGetMapKeysAndValues() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("db.url", "jdbc:h2:mem:test");
        defaults.put("db.user", "sa");
        defaults.put("db.password", "pwd");
        SmallRyeConfig config = buildConfig(defaults);
        Map<String, String> keys = config.getMapKeys("db");
        assertThat(keys.keySet(), containsInAnyOrder("url", "user", "password"));
        Map<String, String> map = config.getValues("db", String.class, String.class);
        assertEquals("jdbc:h2:mem:test", map.get("url"));
        assertEquals("sa", map.get("user"));
        assertEquals("pwd", map.get("password"));
    }

    @Test
    public void testGetOptionalValuePresentAndMissing() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("present", "yes");
        SmallRyeConfig config = buildConfig(defaults);
        Optional<String> present = config.getOptionalValue("present", String.class);
        assertTrue(present.isPresent());
        assertEquals("yes", present.get());

        Optional<String> missing = config.getOptionalValue("missing", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testIsPropertyPresent() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("existent", "value");
        defaults.put("empty", "");
        SmallRyeConfig config = buildConfig(defaults);
        assertTrue(config.isPropertyPresent("existent"));
        // empty string is considered not present by the implementation (value is empty)
        assertFalse(config.isPropertyPresent("empty"));
        assertFalse(config.isPropertyPresent("nonexistent"));
    }

    @Test
    public void testConvertUtilityMethod() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Integer i = config.convert("123", Integer.class);
        assertEquals(Integer.valueOf(123), i);
        assertNull(config.convert(null, Integer.class));
    }

    @Test
    public void testRequireConverterAndGetConverter() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Converter<Integer> intConv = config.requireConverter(Integer.class);
        assertNotNull(intConv);
        Optional<Converter<Integer>> optConv = config.getConverter(Integer.class);
        assertTrue(optConv.isPresent());
        assertSame(intConv, optConv.get());
    }

    @Test
    public void testUnwrap() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    @Test(expected = NoSuchElementException.class)
    public void testGetValueMissingPropertyThrows() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        config.getValue("does.not.exist", String.class);
    }

    @Test(expected = ConfigMessages.class) // we expect a ConfigMessages.converterException wrapped RuntimeException
    public void testGetValueWithInvalidConversionThrows() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("badInt", "notANumber");
        SmallRyeConfig config = buildConfig(defaults);
        // Integer converter will throw IllegalArgumentException which is wrapped by ConfigMessages.converterException
        config.getValue("badInt", Integer.class);
    }

    @Test
    public void testGetRawValue() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("raw.key", "rawValue");
        SmallRyeConfig config = buildConfig(defaults);
        assertEquals("rawValue", config.getRawValue("raw.key"));
        assertNull(config.getRawValue("missing.key"));
    }

    @Test
    public void testGetProfilesReturnsEmptyWhenNoProfileConfigured() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        List<String> profiles = config.getProfiles();
        assertTrue(profiles.isEmpty());
    }

    @Test
    public void testGetPropertyNamesAndLatestPropertyNames() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("prop.one", "1");
        defaults.put("prop.two", "2");
        SmallRyeConfig config = buildConfig(defaults);
        Iterable<String> names = config.getPropertyNames();
        Set<String> nameSet = new HashSet<>();
        names.forEach(nameSet::add);
        assertThat(nameSet, containsInAnyOrder("prop.one", "prop.two"));

        Iterable<String> latest = config.getLatestPropertyNames();
        Set<String> latestSet = new HashSet<>();
        latest.forEach(latestSet::add);
        assertEquals(nameSet, latestSet);
    }

    /* -----------------------------------------------------------------------
     * Edge case / exception handling tests
     * ----------------------------------------------------------------------- */

    @Test
    public void testGetValuesWhenNoIndexedPropertiesFallsBackToLegacyCommaSeparated() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("csv", "a,b,c");
        SmallRyeConfig config = buildConfig(defaults);
        List<String> list = config.getValues("csv", String.class);
        // Legacy conversion splits on commas
        assertThat(list, contains("a", "b", "c"));
    }

    @Test
    public void testGetIndexedOptionalValuesEmptyWhenNoIndexedProperties() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<List<String>> opt = config.getOptionalValues("missing", String.class);
        assertFalse(opt.isPresent());
    }

    @Test
    public void testGetIndexedOptionalValuesCollectsOnlyPresentValues() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("list[0]", "first");
        defaults.put("list[2]", "third"); // intentionally skip index 1
        SmallRyeConfig config = buildConfig(defaults);
        Optional<List<String>> opt = config.getOptionalValues("list", String.class);
        assertTrue(opt.isPresent());
        // The implementation adds values in order of discovered indexes (0,2)
        assertThat(opt.get(), contains("first", "third"));
    }

    @Test
    public void testGetMapIndexedValuesWithCollectionFactory() {
        Map<String, String> defaults = new HashMap<>();
        defaults.put("servers[0].host", "host0");
        defaults.put("servers[0].port", "8080");
        defaults.put("servers[1].host", "host1");
        defaults.put("servers[1].port", "9090");
        SmallRyeConfig config = buildConfig(defaults);
        Map<String, List<String>> map = config.getValues(
                "servers",
                String.class,
                String.class,
                HashMap::new,
                ArrayList::new);
        // Map keys are the server indexes as strings ("0", "1")
        assertThat(map.keySet(), containsInAnyOrder("0", "1"));
        assertThat(map.get("0"), contains("host0", "8080"));
        assertThat(map.get("1"), contains("host1", "9090"));
    }

    @Test(expected = ConfigMessages.class) // Expect wrapped IllegalArgumentException from converter
    public void testConvertValueWithNullResultThrows() {
        // Use a custom converter that returns null for non‑null input.
        // We cannot mock, so we create a simple anonymous Converter.
        Converter<String> nullReturningConverter = new Converter<String>() {
            @Override
            public String convert(String value) {
                return null;
            }
        };
        ConfigValue cv = ConfigValue.builder().withName("null.test").withValue("something").build();
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        // This should trigger the "converterReturnedNull" exception path.
        config.convertValue(cv, nullReturningConverter);
    }

    @Test
    public void testGetConfigSourceByName() {
        // Build a config with a custom source so we can retrieve it by name.
        ConfigSource customSource = new ConfigSource() {
            @Override public Map<String, String> getProperties() { return Collections.singletonMap("foo","bar"); }
            @Override public String getValue(String propertyName) { return "bar"; }
            @Override public String getName() { return "myCustomSource"; }
            @Override public int getOrdinal() { return 500; }
        };
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                .withSources(customSource)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false);
        SmallRyeConfig config = builder.build();
        Optional<ConfigSource> retrieved = config.getConfigSource("myCustomSource");
        assertTrue(retrieved.isPresent());
        assertEquals(customSource, retrieved.get());
    }

    @Test
    public void testGetConfigSourceByNameNotFound() {
        SmallRyeConfig config = buildConfig(Collections.emptyMap());
        Optional<ConfigSource> retrieved = config.getConfigSource("nonexistent");
        assertFalse(retrieved.isPresent());
    }
}
