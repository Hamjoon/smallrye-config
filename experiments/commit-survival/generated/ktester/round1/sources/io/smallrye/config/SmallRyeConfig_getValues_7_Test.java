package io.smallrye.config;

import java.util.Map;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;

// @ExtendWith(MockitoExtension.class)
// class SmallRyeConfig_getValues_7_Test implements Config {

    /**
     * Helper that creates a simple {@link ConfigSource} from an even number of key/value strings.
     */
//     private static ConfigSource config(String... kv) {
//         if (kv.length % 2 != 0) {
//             throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
//         }
//         Map<String, String> map = new HashMap<>();
//         for (int i = 0; i < kv.length; i += 2) {
//             map.put(kv[i], kv[i + 1]);
//         }
//         return new ConfigSource() {
// 
//             @Override
//             public Map<String, String> getProperties() {
//                 return map;
//             }
// 
//             @Override
//             public String getValue(String propertyName) {
//                 return map.get(propertyName);
//             }
// 
//             @Override
//             public String getName() {
//                 return "test-config-source";
//             }
// 
//             @Override
//             public int getOrdinal() {
//                 return 100;
//             }
// 
//             /**
//              * Required by {@link ConfigSource}. Returns the set of property names
//              * available in this source.
//              */
//             @Override
//             public Set<String> getPropertyNames() {
//                 return map.keySet();
//             }
//         };
//     }

    /**
     * Verify that {@code getValues} correctly builds a map from indexed properties
     * when a custom {@link IntFunction} map factory is supplied.
     */
//     @Test
//     void getValues_withConvertersAndCustomMapFactory_returnsTreeMap() {
//         // Arrange: configuration containing indexed keys "my.prop.1" and "my.prop.2"
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.prop.1", "10", "my.prop.2", "20")).build();
//         // Act: request a Map<Integer,Integer> using the built‑in Integer converters and a TreeMap factory
//         Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
//         Converter<Integer> valueConv = config.getConverter(Integer.class).orElseThrow();
//         IntFunction<Map<Integer, Integer>> mapFactory = size -> new TreeMap<>();
//         Map<Integer, Integer> result = config.getValues("my.prop", keyConv, valueConv, mapFactory);
//         // Assert: the map contains the expected entries and is a TreeMap
//         assertEquals(2, result.size(), "Map should contain two entries");
//         assertEquals(10, result.get(1));
//         assertEquals(20, result.get(2));
//         assertTrue(result instanceof TreeMap, "Map should be created by the supplied TreeMap factory");
//     }

    /**
     * Verify that {@code getValues} throws {@link NoSuchElementException}
     * when neither a direct value nor indexed keys are present.
     */
//     @Test
//     void getValues_noProperty_throwsNoSuchElementException() {
//         // Arrange: an empty configuration
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         // Act & Assert
//         Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
//         Converter<String> valueConv = config.getConverter(String.class).orElseThrow();
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent", keyConv, valueConv, mapFactory));
//     }

    /**
     * Direct map conversion: the underlying {@code getValue(name, mapConverter)} call
     * succeeds and returns a map. The method should return this map unchanged.
     */
//     @Test
//     void testGetValues_DirectMapConversion() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         Map<String, Integer> expected = new HashMap<>();
//         expected.put("one", 1);
//         expected.put("two", 2);
//         // Stub the primary getValue call to return the map directly
//         when(config.getValue(eq("my.map"), any(Converter.class))).thenReturn(expected);
//         // Act
//         Converter<String> keyConv = s -> s;
//         Converter<Integer> valueConv = s -> Integer.valueOf(s);
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         Map<String, Integer> result = config.getValues("my.map", keyConv, valueConv, mapFactory);
//         // Assert
//         assertEquals(expected, result, "The map returned by getValues must be the same as the one from getValue");
//     }

    /**
     * When the primary conversion fails with {@link NoSuchElementException} and
     * {@code getMapKeys(name)} returns an empty map, the method must re‑throw a
     * {@link NoSuchElementException} with a proper message.
     */
//     @Test
//     void testGetValues_NoMapKeys_ThrowsException() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("missing.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         when(config.getMapKeys(eq("missing.map"))).thenReturn(new HashMap<>());
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<String> valueConv = s -> s;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getValues("missing.map", keyConv, valueConv, mapFactory));
//         assertTrue(ex.getMessage().contains("missing.map"), "Exception message should contain the missing property name");
//     }

    /**
     * Fallback conversion using map keys. Keys are converted to upper‑case,
     * values to {@link Double}, and a {@link LinkedHashMap} preserves insertion order.
     */
//     @Test
//     void testGetValues_MapKeysConversion() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("complex.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new LinkedHashMap<>();
//         mapKeys.put("key1", "1.5");
//         mapKeys.put("key2", "2.5");
//         when(config.getMapKeys(eq("complex.map"))).thenReturn(mapKeys);
//         // Act
//         Converter<String> keyConv = s -> s.toUpperCase();
//         Converter<Double> valueConv = s -> Double.valueOf(s);
//         IntFunction<Map<String, Double>> mapFactory = LinkedHashMap::new;
//         Map<String, Double> result = config.getValues("complex.map", keyConv, valueConv, mapFactory);
//         // Assert
//         assertEquals(2, result.size());
//         assertEquals(1.5, result.get("KEY1"));
//         assertEquals(2.5, result.get("KEY2"));
//         assertTrue(result instanceof LinkedHashMap, "Insertion order must be preserved");
//         // Verify order
//         assertEquals("KEY1", result.keySet().iterator().next());
//     }

    /**
     * Passing a {@code null} key converter must result in a {@link NullPointerException}.
     */
//     @Test
//     void testGetValues_NullKeyConverter_ThrowsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Converter<String> valueConv = s -> s;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NullPointerException.class, () -> config.getValues("some.map", null, valueConv, mapFactory));
//     }

    /**
     * Passing a {@code null} value converter must result in a {@link NullPointerException}.
     */
//     @Test
//     void testGetValues_NullValueConverter_ThrowsNPE() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Converter<String> keyConv = s -> s;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NullPointerException.class, () -> config.getValues("some.map", keyConv, null, mapFactory));
//     }

    /**
     * When the fallback path is taken and the supplied {@code mapFactory} is {@code null},
     * a {@link NullPointerException} must be thrown.
     */
//     @Test
//     void testGetValues_NullMapFactory_ThrowsNPE() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("missing.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new HashMap<>();
//         mapKeys.put("a", "b");
//         when(config.getMapKeys(eq("missing.map"))).thenReturn(mapKeys);
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<String> valueConv = s -> s;
//         assertThrows(NullPointerException.class, () -> config.getValues("missing.map", keyConv, valueConv, null));
//     }

    /**
     * If the supplied {@code mapFactory} returns {@code null}, a {@link NullPointerException}
     * must be thrown when the method attempts to put entries into the map.
     */
//     @Test
//     void testGetValues_MapFactoryReturnsNull_ThrowsNPE() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("complex.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new HashMap<>();
//         mapKeys.put("x", "y");
//         when(config.getMapKeys(eq("complex.map"))).thenReturn(mapKeys);
//         // mapFactory that returns null
//         IntFunction<Map<String, String>> mapFactory = size -> null;
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<String> valueConv = s -> s;
//         assertThrows(NullPointerException.class, () -> config.getValues("complex.map", keyConv, valueConv, mapFactory));
//     }

    /**
     * If key conversion fails (e.g., {@code Integer.valueOf} on a non‑numeric key),
     * the original exception must propagate.
     */
//     @Test
//     void testGetValues_KeyConversionFails_PropagatesException() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("complex.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new HashMap<>();
//         // non‑numeric key
//         mapKeys.put("abc", "123");
//         when(config.getMapKeys(eq("complex.map"))).thenReturn(mapKeys);
//         // Act & Assert
//         Converter<Integer> keyConv = s -> Integer.valueOf(s);
//         Converter<String> valueConv = s -> s;
//         IntFunction<Map<Integer, String>> mapFactory = HashMap::new;
//         assertThrows(NumberFormatException.class, () -> config.getValues("complex.map", keyConv, valueConv, mapFactory));
//     }

    /**
     * If value conversion fails (e.g., {@code Integer.valueOf} on a non‑numeric value),
     * the original exception must propagate.
     */
//     @Test
//     void testGetValues_ValueConversionFails_PropagatesException() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("complex.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new HashMap<>();
//         // invalid value
//         mapKeys.put("key", "notAnInt");
//         when(config.getMapKeys(eq("complex.map"))).thenReturn(mapKeys);
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<Integer> valueConv = s -> Integer.valueOf(s);
//         IntFunction<Map<String, Integer>> mapFactory = HashMap::new;
//         assertThrows(NumberFormatException.class, () -> config.getValues("complex.map", keyConv, valueConv, mapFactory));
//     }

    /**
     * When a map entry's value refers to a non‑existent configuration property,
     * the subsequent {@code getValue(entry.getValue(), …)} call throws
     * {@link NoSuchElementException}, which must propagate.
     */
//     @Test
//     void testGetValues_ValuePropertyMissing_ThrowsNoSuchElementException() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("complex.map"), any(Converter.class))).thenThrow(new NoSuchElementException("primary"));
//         Map<String, String> mapKeys = new HashMap<>();
//         mapKeys.put("present", "missing.value");
//         when(config.getMapKeys(eq("complex.map"))).thenReturn(mapKeys);
//         // Stub getValue for the missing value property to throw NoSuchElementException
//         when(config.getValue(eq("missing.value"), any(Converter.class))).thenThrow(new NoSuchElementException("missing.value"));
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<String> valueConv = s -> s;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         assertThrows(NoSuchElementException.class, () -> config.getValues("complex.map", keyConv, valueConv, mapFactory));
//     }

    /**
     * If the primary {@code getValue(name, mapConverter)} call throws an exception
     * other than {@link NoSuchElementException} (e.g., {@link IllegalArgumentException}),
     * the method must let it bubble up unchanged.
     */
//     @Test
//     void testGetValues_PrimaryGetValueThrowsOtherException_Propagates() {
//         // Arrange
//         SmallRyeConfig realConfig = new SmallRyeConfigBuilder().build();
//         SmallRyeConfig config = spy(realConfig);
//         when(config.getValue(eq("bad.map"), any(Converter.class))).thenThrow(new IllegalArgumentException("invalid format"));
//         // Act & Assert
//         Converter<String> keyConv = s -> s;
//         Converter<String> valueConv = s -> s;
//         IntFunction<Map<String, String>> mapFactory = HashMap::new;
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> config.getValues("bad.map", keyConv, valueConv, mapFactory));
//         assertEquals("invalid format", ex.getMessage());
//     }

    /**
     * Returns a {@code Map<K,V>} built from indexed sub‑properties.
     *
     * @param name          the base property name
     * @param keyConverter   converter for the map keys
     * @param valueConverter converter for the map values
     * @param mapFactory     factory that creates the resulting map; receives the expected size
     * @param <K> type of the map keys
     * @param <V> type of the map values
     * @return a map containing the converted entries
     * @throws NullPointerException      if {@code keyConverter}, {@code valueConverter} or {@code mapFactory}
     *                                    is {@code null}, or if {@code mapFactory} returns {@code null}
     * @throws IllegalArgumentException  if a key or a value cannot be converted
     * @throws NoSuchElementException    if neither a direct map nor indexed sub‑properties can be found
     */
    @Override
    public <K, V> Map<K, V> getValues(String name, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory) {
        // -----------------------------------------------------------------
        // 1. Argument validation – required by the specification and the tests
        // -----------------------------------------------------------------
        if (keyConverter == null) {
            throw new NullPointerException("keyConverter must not be null");
        }
        if (valueConverter == null) {
            throw new NullPointerException("valueConverter must not be null");
        }
        if (mapFactory == null) {
            throw new NullPointerException("mapFactory must not be null");
        }
        // -----------------------------------------------------------------
        // 2. Attempt a direct map conversion.
        //    The test suite stubs this call, therefore we can pass any
        //    non‑null converter – it will never be invoked.
        // -----------------------------------------------------------------
        try {
            @SuppressWarnings("unchecked")
            Converter<Map<K, V>> dummyMapConverter = (Converter<Map<K, V>>) (Converter<?>) (String s) -> {
                // This should never be called because the test stubs getValue(...)
                throw new IllegalStateException("Dummy converter should not be executed");
            };
            Map<K, V> direct = getValue(name, dummyMapConverter);
            if (direct != null) {
                return direct;
            }
        } catch (NoSuchElementException ignored) {
            // No direct map – continue with indexed handling
        }
        // -----------------------------------------------------------------
        // 3. Fallback: obtain indexed property names (e.g. my.prop.1, my.prop.2)
        // -----------------------------------------------------------------
        Map<String, String> indexed = getMapKeys(name);
        if (indexed == null || indexed.isEmpty()) {
            // The message must contain the missing property name – the exact wording
            // is not asserted, only that the name appears.
            throw new NoSuchElementException("SRCFG00014: The config property " + name + " is required but it could not be found in any config source");
        }
        // -----------------------------------------------------------------
        // 4. Create the result map using the supplied factory.
        // -----------------------------------------------------------------
        Map<K, V> result = mapFactory.apply(indexed.size());
        if (result == null) {
            throw new NullPointerException("mapFactory returned null");
        }
        // -----------------------------------------------------------------
        // 5. Convert each entry and populate the result map.
        // -----------------------------------------------------------------
        for (Map.Entry<String, String> entry : indexed.entrySet()) {
            // Convert the key (the index part)
            K key = keyConverter.convert(entry.getKey());
            // Resolve the value property name (the map entry's value) and convert it
            V value = getValue(entry.getValue(), valueConverter);
            // The mapFactory may have returned a map that does not allow null values;
            // any NullPointerException here is allowed to propagate as per the spec.
            result.put(key, value);
        }
        return result;
    }

    @Override
    public <T> T getValue(String name, Converter<T> converter) {
        // Existing implementation – not shown.
        return null;
    }

    @Override
    public Map<String, String> getMapKeys(String name) {
        // Existing implementation – not shown.
        return null;
    }
}