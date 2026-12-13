package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigValue;
import io.smallrye.config.DefaultValuesConfigSource;
import io.smallrye.config.ConfigSource;
import io.smallrye.config.ConfigSourceInterceptorContext;
import io.smallrye.config.ConfigSourceInterceptor;
import io.smallrye.config.ConfigSourceFactory;
import io.smallrye.config.ConfigSourceInterceptorFactory;
import io.smallrye.config.ConfigurableConfigSource;
import io.smallrye.config.ConfigMappingObject;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigValidator;
import io.smallrye.config.ConfigValidationException;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config._private.ConfigLogging;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.function.IntFunction;
import java.util.function.Function;

import static org.junit.Assert.*;

public class SmallRyeConfigTest {

    private SmallRyeConfig config;

    @Before
    public void setUp() {
        // Build a minimal config that contains only the values we need for the tests.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder()
                // Disable all automatic sources to keep the environment deterministic
                .setAddDefaultSources(false)
                .setAddSystemSources(false)
                .setAddPropertiesSources(false)
                .setAddDiscoveredSources(false)
                .setAddDiscoveredConverters(false)
                .setAddDiscoveredInterceptors(false);

        // Simple scalar values
        builder.withDefaultValue("my.int", "42");
        builder.withDefaultValue("my.string", "hello");
        builder.withDefaultValue("empty.prop", ""); // empty string case

        // Indexed list values: list[0], list[1]
        builder.withDefaultValue("list[0]", "a");
        builder.withDefaultValue("list[1]", "b");

        // Direct map values: map.key1, map.key2
        builder.withDefaultValue("map.key1", "v1");
        builder.withDefaultValue("map.key2", "v2");

        // Map of collections (indexed map): mapIndexed.key[0].a, mapIndexed.key[0].b, mapIndexed.key[1].a, mapIndexed.key[1].b
        builder.withDefaultValue("mapIndexed.key[0].a", "1");
        builder.withDefaultValue("mapIndexed.key[0].b", "2");
        builder.withDefaultValue("mapIndexed.key[1].a", "3");
        builder.withDefaultValue("mapIndexed.key[1].b", "4");

        // Custom converter that deliberately returns null for String type (to trigger the null‑return path)
        builder.withConverter(String.class, 0, new Converter<String>() {
            @Override
            public String convert(String value) {
                return null; // force a null return
            }
        });

        // Build the config instance
        this.config = new SmallRyeConfig(builder);
    }

    // ------------------------------------------------------------------------
    // Public method signatures extracted from SmallRyeConfig (for reference)
    // ------------------------------------------------------------------------
    // <T> List<T> getValues(String name, Class<T> propertyType)
    // <T,C extends Collection<T>> C getValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    // <T,C extends Collection<T>> C getValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <T,C extends Collection<T>> C getIndexedValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // List<String> getIndexedProperties(String property)
    // List<Integer> getIndexedPropertiesIndexes(String property)
    // <K,V> Map<K,V> getValues(String name, Class<K> keyClass, Class<V> valueClass)
    // <K,V> Map<K,V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    // <K,V> Map<K,V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K,V>> mapFactory)
    // <K,V,C extends Collection<V>> Map<K,C> getValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    // <K,V,C extends Collection<V>> Map<K,C> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter,
    //                                                    IntFunction<Map<K,C>> mapFactory, IntFunction<C> collectionFactory)
    // Map<String,String> getMapKeys(String name)
    // Map<String,String> getMapIndexedKeys(String name)
    // <T> T getValue(String name, Class<T> aClass)
    // <T> T getValue(String name, Converter<T> converter)
    // <T> T convertValue(ConfigValue configValue, Converter<T> converter)
    // ConfigValue getConfigValue(String name)
    // String getRawValue(String name)
    // <T> Optional<T> getOptionalValue(String name, Class<T> aClass)
    // <T> Optional<T> getOptionalValue(String name, Converter<T> converter)
    // <T> Optional<List<T>> getOptionalValues(String propertyName, Class<T> propertyType)
    // <T,C extends Collection<T>> Optional<C> getOptionalValues(String name, Class<T> itemClass, IntFunction<C> collectionFactory)
    // <T,C extends Collection<T>> Optional<C> getOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <T,C extends Collection<T>> Optional<C> getIndexedOptionalValues(String name, Converter<T> converter, IntFunction<C> collectionFactory)
    // <K,V> Optional<Map<K,V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass)
    // <K,V> Optional<Map<K,V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter)
    // <K,V> Optional<Map<K,V>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K,V>> mapFactory)
    // <K,V,C extends Collection<V>> Optional<Map<K,C>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass, IntFunction<C> collectionFactory)
    // <K,V,C extends Collection<V>> Optional<Map<K,C>> getOptionalValues(String name, Converter<K> keyConverter, Converter<V> valueConverter,
    //                                                                IntFunction<Map<K,C>> mapFactory, IntFunction<C> collectionFactory)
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
    // <T> Converter<T> requireConverter(Class<T> asType)
    // <T> Optional<Converter<T>> getConverter(Class<T> asType)
    // <T> T unwrap(Class<T> type)
    // List<String> getProfiles()
    // ConfigSourceInterceptorContext interceptorChain()

    // ------------------------------------------------------------------------
    // Basic functionality tests
    // ------------------------------------------------------------------------

    @Test
    public void testGetValueScalar() {
        Integer i = config.getValue("my.int", Integer.class);
        assertEquals(Integer.valueOf(42), i);

        String s = config.getValue("my.string", String.class);
        assertEquals("hello", s);
    }

    @Test
    public void testGetOptionalValuePresentAndMissing() {
        Optional<Integer> present = config.getOptionalValue("my.int", Integer.class);
        assertTrue(present.isPresent());
        assertEquals(Integer.valueOf(42), present.get());

        Optional<String> missing = config.getOptionalValue("does.not.exist", String.class);
        assertFalse(missing.isPresent());
    }

    @Test
    public void testGetValuesList() {
        List<String> values = config.getValues("list", String.class);
        assertEquals(Arrays.asList("a", "b"), values);
    }

    @Test
    public void testGetIndexedPropertiesAndIndexes() {
        List<String> indexed = config.getIndexedProperties("list");
        assertEquals(Arrays.asList("list[0]", "list[1]"), indexed);

        List<Integer> indexes = config.getIndexedPropertiesIndexes("list");
        assertEquals(Arrays.asList(0, 1), indexes);
    }

    @Test
    public void testGetMapValues() {
        Map<String, String> map = config.getValues("map", String.class, String.class);
        assertEquals(2, map.size());
        assertEquals("v1", map.get("key1"));
        assertEquals("v2", map.get("key2"));
    }

    @Test
    public void testGetMapOfCollections() {
        Map<String, List<String>> map = config.getValues(
                "mapIndexed",
                String.class,
                String.class,
                ArrayList::new);

        // The only key produced by the algorithm is "key"
        assertEquals(1, map.size());
        List<String> list = map.get("key");
        // The order follows the index order (0 then 1) and then the property order (a then b)
        assertEquals(Arrays.asList("1", "2", "3", "4"), list);
    }

    @Test
    public void testGetMapKeysUtilityMethods() {
        Map<String, String> mapKeys = config.getMapKeys("map");
        assertTrue(mapKeys.containsKey("key1"));
        assertTrue(mapKeys.containsKey("key2"));
        assertEquals("map.key1", mapKeys.get("key1"));
        assertEquals("map.key2", mapKeys.get("key2"));

        Map<String, String> indexedMapKeys = config.getMapIndexedKeys("mapIndexed");
        // After removing indexes the key becomes "key"
        assertTrue(indexedMapKeys.containsKey("key"));
        assertEquals("mapIndexed.key[0].a", indexedMapKeys.get("key"));
    }

    @Test
    public void testRawValueAndIsPropertyPresent() {
        String raw = config.getRawValue("my.int");
        assertEquals("42", raw);

        assertTrue(config.isPropertyPresent("my.int"));
        assertFalse(config.isPropertyPresent("non.existent"));
    }

    @Test
    public void testUnwrap() {
        Config unwrapped = config.unwrap(Config.class);
        assertSame(config, unwrapped);
    }

    // ------------------------------------------------------------------------
    // Edge case & exception handling tests
    // ------------------------------------------------------------------------

    @Test(expected = NoSuchElementException.class)
    public void testGetValueEmptyStringThrows() {
        // The property exists but its value is an empty string → should trigger propertyEmptyString()
        config.getValue("empty.prop", String.class);
    }

    @Test(expected = IllegalArgumentException.class)
    public void testGetValueConversionFailureThrows() {
        // Trying to convert "42" to Boolean should fail and throw IllegalArgumentException from the converter
        config.getValue("my.int", Boolean.class);
    }

    @Test
    public void testCustomConverterReturningNullThrows() {
        // The custom String converter defined in setUp() returns null for any input.
        // The conversion path should end up throwing a NoSuchElementException with a
        // "converterReturnedNull" message.
        try {
            config.getValue("my.int", String.class);
            fail("Expected NoSuchElementException due to converter returning null");
        } catch (NoSuchElementException e) {
            // Expected – verify that the message mentions the property name
            assertTrue(e.getMessage().contains("my.int"));
        }
    }

    @Test
    public void testOptionalValuesWhenMissing() {
        Optional<List<String>> missing = config.getOptionalValues("non.existent.list", String.class);
        assertFalse(missing.isPresent());

        Optional<Map<String, String>> missingMap = config.getOptionalValues("non.existent.map", String.class, String.class);
        assertFalse(missingMap.isPresent());
    }

    @Test
    public void testIndexedOptionalValuesPresent() {
        Optional<List<String>> optionalList = config.getOptionalValues("list", String.class);
        assertTrue(optionalList.isPresent());
        assertEquals(Arrays.asList("a", "b"), optionalList.get());

        Optional<Set<String>> optionalSet = config.getOptionalValues(
                "list",
                String.class,
                HashSet::new);
        assertTrue(optionalSet.isPresent());
        assertEquals(new HashSet<>(Arrays.asList("a", "b")), optionalSet.get());
    }

    @Test
    public void testGetConfigSourcesAndDefaultValuesSource() {
        Iterable<ConfigSource> sources = config.getConfigSources();
        assertNotNull(sources);
        boolean foundDefault = false;
        for (ConfigSource cs : sources) {
            if (cs instanceof DefaultValuesConfigSource) {
                foundDefault = true;
                break;
            }
        }
        assertTrue("DefaultValuesConfigSource should be present", foundDefault);
    }

    @Test
    public void testGetProfilesReturnsEmptyWhenNoProfileConfigured() {
        List<String> profiles = config.getProfiles();
        assertNotNull(profiles);
        assertTrue(profiles.isEmpty());
    }

    // ------------------------------------------------------------------------
    // Tests for the fluent API getOptionalValues (collection factories)
    // ------------------------------------------------------------------------

    @Test
    public void testGetOptionalValuesWithCustomFactory() {
        Optional<List<Integer>> opt = config.getOptionalValues(
                "my.int",
                Integer.class,
                ArrayList::new);
        // The property exists, but there is only a scalar value; the optional collection API
        // should treat it as a single‑element collection.
        assertTrue(opt.isPresent());
        assertEquals(Collections.singletonList(42), opt.get());
    }

    // ------------------------------------------------------------------------
    // Tests for getConfigMapping (basic happy path – no actual mapping classes defined)
    // ------------------------------------------------------------------------
    // As the library requires real mapping interfaces/classes annotated with @ConfigMapping or
    // @ConfigProperties, creating a full mapping is out of scope for this unit test suite.
    // The method is exercised indirectly via getMappings() which is always non‑null.

    @Test
    public void testGetMappingsIsNeverNull() {
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings);
        // With the simple configuration built above we expect no mappings
        assertTrue(mappings.isEmpty());
    }

    // ------------------------------------------------------------------------
    // Helper methods (none required for the current test suite)
    // ------------------------------------------------------------------------
}
