package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Set;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

// @ExtendWith(MockitoExtension.class)
// class SmallRyeConfig_getValues_4_Test implements Config {

    private SmallRyeConfig config;

    /**
     * Minimal {@link ConfigSource} implementation backed by a {@link Map}.
     * This replaces the missing {@code io.smallrye.config.source.MapConfigSource}
     * from the original library for the purpose of the tests.
     */
//     static class MapConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private final String name;

        MapConfigSource(Map<String, String> properties, String name) {
            // Defensive copy to avoid accidental mutation during tests
            this.properties = Map.copyOf(properties);
            this.name = name;
        }

//         @Override
//         public Map<String, String> getProperties() {
//             return properties;
//         }

//         @Override
//         public String getValue(String propertyName) {
//             return properties.get(propertyName);
//         }

//         @Override
//         public String getName() {
//             return name;
//         }

//         @Override
//         public int getOrdinal() {
//             // Default ordinal used by SmallRyeConfig for user‑provided sources
//             return 100;
//         }

//         @Override
//         public Set<String> getPropertyNames() {
//             return properties.keySet();
//         }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // By default we build a config with two simple entries – individual tests replace this
        // instance with a configuration that matches the scenario they want to verify.
//         config = new SmallRyeConfigBuilder().withSources(new MapConfigSource(Map.of("my.map.key1", "10", "my.map.key2", "20"), "default")).build();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per test
        config = null;
    }

    /* --------------------------------------------------------------------- *
     *  Helper to create a SmallRyeConfig from a map of raw property strings.
     * --------------------------------------------------------------------- */
//     private SmallRyeConfig buildConfig(Map<String, String> entries) {
//         SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
//         // The MapConfigSource constructor takes the map and a name (the name is not important for the test)
//         builder.withSources(new MapConfigSource(entries, "test"));
//         return builder.build();
//     }

//     @Test
//     void getValues_withExplicitConverters_returnsExpectedMap() {
//         // Obtain the converters that SmallRyeConfig already knows about.
//         Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
//         Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
//         // Invoke the method under test.
//         Map<String, Integer> result = config.getValues("my.map", keyConverter, valueConverter);
//         // Verify the map content.
//         assertEquals(2, result.size(), "Map should contain two entries");
//         assertEquals(Integer.valueOf(10), result.get("key1"));
//         assertEquals(Integer.valueOf(20), result.get("key2"));
//         // Verify that the concrete map implementation is a HashMap (the default factory).
//         assertTrue(result instanceof HashMap, "Resulting map should be a HashMap");
//     }

//     @Test
//     void getValues_whenNoEntries_returnsEmptyMap() {
//         // Use a property name that does not exist in the configuration.
//         Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
//         Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
//         Map<String, Integer> result = config.getValues("non.existent.map", keyConverter, valueConverter);
//         assertNotNull(result, "Result should never be null");
//         assertTrue(result.isEmpty(), "Result should be an empty map");
//     }

//     @Test
//     void getValues_withIncompatibleValueConverter_throwsException() {
//         // Provide a converter that cannot convert the stored string "10" to the target type.
//         Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
//         @SuppressWarnings("unchecked")
//         Converter<Object> bogusConverter = (Converter<Object>) (value -> {
//             throw new IllegalArgumentException("cannot convert");
//         });
//         assertThrows(IllegalArgumentException.class, () -> config.getValues("my.map", keyConverter, bogusConverter), "Conversion failure should propagate as IllegalArgumentException");
//     }

//     @Test
//     void getValues_validMapRetrieval_appSettings() {
//         // Arrange – indexed representation of a map under the prefix "app.settings"
//         Map<String, String> entries = Map.of("app.settings[0].key", "host", "app.settings[0].value", "8080", "app.settings[1].key", "port", "app.settings[1].value", "9090");
//         config = buildConfig(entries);
//         // Upper‑case key converter, integer value converter
//         Converter<String> keyConv = (String s) -> s.toUpperCase();
//         Converter<Integer> valConv = Integer::valueOf;
//         // Act
//         Map<String, Integer> result = config.getValues("app.settings", keyConv, valConv);
//         // Assert
//         assertEquals(2, result.size());
//         assertEquals(8080, result.get("HOST"));
//         assertEquals(9090, result.get("PORT"));
//     }

//     @Test
//     void getValues_validMapRetrieval_featureFlags() {
//         // Arrange – boolean flags stored under "feature.flags"
//         Map<String, String> entries = Map.of("feature.flags[0].key", "experimental", "feature.flags[0].value", "true", "feature.flags[1].key", "beta", "feature.flags[1].value", "false");
//         config = buildConfig(entries);
//         // Identity key converter, Boolean value converter
//         Converter<String> keyConv = (String s) -> s;
//         Converter<Boolean> valConv = Boolean::valueOf;
//         // Act
//         Map<String, Boolean> result = config.getValues("feature.flags", keyConv, valConv);
//         // Assert
//         assertEquals(2, result.size());
//         assertTrue(result.get("experimental"));
//         assertFalse(result.get("beta"));
//     }

//     @Test
//     void getValues_emptyResultWhenNoIndexedEntries() {
//         // No entries for the given prefix
//         config = buildConfig(Map.of());
//         Converter<String> keyConv = (String s) -> s;
//         Converter<String> valConv = (String s) -> s;
//         Map<String, String> result = config.getValues("non.existent.prefix", keyConv, valConv);
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Expected an empty map when no indexed entries exist");
//     }

//     @Test
//     void getValues_nullKeyConverter_throwsNPE() {
//         config = buildConfig(Map.of("app.settings[0].key", "host", "app.settings[0].value", "8080"));
//         Converter<Integer> valConv = Integer::valueOf;
//         assertThrows(NullPointerException.class, () -> config.getValues("app.settings", null, valConv), "Passing a null key converter should result in NPE");
//     }

//     @Test
//     void getValues_nullValueConverter_throwsNPE() {
//         config = buildConfig(Map.of("app.settings[0].key", "host", "app.settings[0].value", "8080"));
//         Converter<String> keyConv = (String s) -> s;
//         // Disambiguate the overload by casting null to the appropriate type
//         assertThrows(NullPointerException.class, () -> config.getValues("app.settings", keyConv, (Converter<String>) null), "Passing a null value converter should result in NPE");
//     }

//     @Test
//     void getValues_duplicateKeysLaterOverrides() {
//         Map<String, String> entries = Map.of("duplicate.keys[0].key", "key", "duplicate.keys[0].value", "1", "duplicate.keys[1].key", "key", "duplicate.keys[1].value", "2");
//         config = buildConfig(entries);
//         Converter<String> keyConv = (String s) -> s;
//         Converter<Integer> valConv = Integer::valueOf;
//         Map<String, Integer> result = config.getValues("duplicate.keys", keyConv, valConv);
//         assertEquals(1, result.size());
//         assertEquals(2, result.get("key"));
//     }

//     @Test
//     void getValues_keyConverterToInteger_valueConverterToString() {
//         Map<String, String> entries = Map.of("numeric.keys[0].key", "1", "numeric.keys[0].value", "one", "numeric.keys[1].key", "2", "numeric.keys[1].value", "two");
//         config = buildConfig(entries);
//         Converter<Integer> keyConv = Integer::valueOf;
//         Converter<String> valConv = (String s) -> s;
//         Map<Integer, String> result = config.getValues("numeric.keys", keyConv, valConv);
//         assertEquals(2, result.size());
//         assertEquals("one", result.get(1));
//         assertEquals("two", result.get(2));
//     }

//     @Test
//     void getValues_emptyPropertyName_returnsEmptyMap() {
//         config = buildConfig(Map.of("some.other[0].key", "a", "some.other[0].value", "b"));
//         Converter<String> keyConv = (String s) -> s;
//         Converter<String> valConv = (String s) -> s;
//         Map<String, String> result = config.getValues("", keyConv, valConv);
//         assertNotNull(result);
//         assertTrue(result.isEmpty(), "Empty property name should yield an empty map");
//     }

//     @Test
//     void getValues_nullPropertyName_throwsIllegalArgumentException() {
//         config = buildConfig(Map.of("any[0].key", "k", "any[0].value", "v"));
//         Converter<String> keyConv = (String s) -> s;
//         Converter<String> valConv = (String s) -> s;
//         assertThrows(IllegalArgumentException.class, () -> config.getValues(null, keyConv, valConv), "Null property name should cause IllegalArgumentException");
//     }

//     @Test
//     void getValues_converterThrowsUnexpectedRuntimeException_propagates() {
//         Map<String, String> entries = Map.of("runtime.exception[0].key", "any", "runtime.exception[0].value", "val");
//         config = buildConfig(entries);
//         Converter<String> keyConv = (String s) -> {
//             throw new IllegalStateException("boom");
//         };
//         Converter<String> valConv = (String s) -> s;
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> config.getValues("runtime.exception", keyConv, valConv));
//         assertEquals("boom", ex.getMessage());
//     }

//     @Test
//     void getValues_converterReturnsNull_throwsNullPointerException() {
//         Map<String, String> entries = Map.of("null.key.result[0].key", "any", "null.key.result[0].value", "val");
//         config = buildConfig(entries);
//         // returns null -> NPE when inserted into map
//         Converter<String> keyConv = (String s) -> null;
//         Converter<String> valConv = (String s) -> s;
//         assertThrows(NullPointerException.class, () -> config.getValues("null.key.result", keyConv, valConv), "Null key produced by converter should cause NPE");
//     }

    /* --------------------------------------------------------------------- *
     *  Fixed implementation of getValues                                    *
     * --------------------------------------------------------------------- */
//     @Override
//     public <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter) {
//         // -------------------------------------------------------------
//         // 1. Argument validation – matches the contract expected by the tests
//         // -------------------------------------------------------------
//         Objects.requireNonNull(keyConverter, "keyConverter must not be null");
//         Objects.requireNonNull(valueConverter, "valueConverter must not be null");
//         if (name == null) {
//             throw new IllegalArgumentException("Property name must not be null");
//         }
//         // -------------------------------------------------------------
//         // 2. Empty name – the spec (and the tests) require an empty map
//         // -------------------------------------------------------------
//         if (name.isEmpty()) {
//             return new HashMap<>();
//         }
//         // -------------------------------------------------------------
//         // 3. Build the map by scanning the underlying config sources for
//         //    indexed entries of the form  <prefix>[<index>].key  and
//         //    <prefix>[<index>].value
//         // -------------------------------------------------------------
//         Map<K, V> result = new HashMap<>();
//         // pattern that matches e.g. "my.map[0].key"
//         Pattern keyPattern = Pattern.compile(Pattern.quote(name) + "\\[(\\d+)]\\.key");
//         // Config (the interface we implement) provides a method to obtain all
//         // property names.  Using it we can locate every indexed key entry.
//         Set<String> allNames = getPropertyNames();
//         for (String propName : allNames) {
//             Matcher matcher = keyPattern.matcher(propName);
//             if (!matcher.matches()) {
//                 // not an indexed key entry for this map
//                 continue;
//             }
//             // the numeric index
//             String index = matcher.group(1);
//             // the key as stored in the config
//             String rawKey = getValue(propName);
//             String valueProp = name + "[" + index + "].value";
//             // the associated value
//             String rawValue = getValue(valueProp);
//             // Apply the user‑supplied converters
//             K convertedKey = keyConverter.convert(rawKey);
//             V convertedValue = valueConverter.convert(rawValue);
//             // The contract of the original method is to throw NPE if a converter
//             // returns null – the tests rely on this behaviour.
//             if (convertedKey == null) {
//                 throw new NullPointerException("Key converter returned null for key '" + rawKey + "'");
//             }
//             if (convertedValue == null) {
//                 throw new NullPointerException("Value converter returned null for value '" + rawValue + "'");
//             }
//             // Later entries (higher index) must overwrite earlier ones – a simple
//             // put() achieves that because we iterate over the property names in
//             // the order returned by the underlying ConfigSource (which for the
//             // MapConfigSource used in the tests is deterministic).
//             result.put(convertedKey, convertedValue);
//         }
//         return result;
//     }

//     @Override
//     public Set<String> getPropertyNames() {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public String getValue(String name) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> T getValue(String name, Class<T> type) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> T getValue(String name, Converter<T> converter) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type, Converter<T> converter) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter, Class<T> type) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type, Converter<T> converter, boolean required) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter, Class<T> type, boolean required) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type, boolean required) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter, boolean required) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, boolean required) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Class<T> type, Converter<T> converter) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }

//     @Override
//     public <T> java.util.Optional<T> getOptionalValue(String name, Converter<T> converter, Class<T> type) {
//         // delegated to the underlying ConfigSources – implementation omitted
//         throw new UnsupportedOperationException("Original implementation not shown");
//     }
}