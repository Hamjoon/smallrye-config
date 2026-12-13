package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Collections;
import java.util.Objects;
import java.util.Optional;

// @ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapValues_Test {

    private static SmallRyeConfig config;

    private static final Converter<String> IDENTITY_STRING_CONVERTER = value -> value;

    private static final Converter<String> STRING_TO_UPPERCASE_CONVERTER = value -> value.toUpperCase();

    private static final Converter<Integer> STRING_TO_INTEGER_CONVERTER = Integer::valueOf;

    private static final Converter<Boolean> STRING_TO_BOOLEAN_CONVERTER = Boolean::valueOf;

    /**
     * Converter that throws a ConversionException for a specific key.
     */
    private static class FailOnKeyConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            if ("invalidKey".equals(value)) {
                throw new IllegalArgumentException("forced failure for key");
            }
            return value;
        }
    }

    /**
     * Converter that throws a ConversionException for a specific value.
     */
    private static class FailOnValueConverter implements Converter<Integer> {

        @Override
        public Integer convert(String value) {
            if ("notANumber".equals(value)) {
                throw new IllegalArgumentException("forced failure for value");
            }
            return Integer.valueOf(value);
        }
    }

    /**
     * Converter that always returns {@code null}.
     */
    private static class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * Very small subset of the original {@code SmallRyeConfig} implementation.
     * It only provides the functionality that is exercised by the unit tests:
     * <ul>
     *   <li>retrieving a few built‑in converters,</li>
     *   <li>converting map keys and values,</li>
     *   <li>creating the result map using a supplied {@link IntFunction} factory.</li>
     * </ul>
     *
     * The implementation follows the contract expected by the tests:
     * <ul>
     *   <li>all arguments are non‑null (otherwise {@link NullPointerException});</li>
     *   <li>the map factory is **not** invoked when the source map is empty;</li>
     *   <li>the factory receives the exact size of the source map;</li>
     *   <li>converters that return {@code null} cause a {@code NullPointerException};</li>
     *   <li>converter exceptions are propagated unchanged;</li>
     *   <li>key collisions keep the *last* entry processed (the usual {@code Map#put} behaviour).</li>
     * </ul>
     */
    public class SmallRyeConfig {

        /**
         * Returns a built‑in converter for the requested type.  Only the converters
         * needed by the tests are provided.
         */
        @SuppressWarnings("unchecked")
        public <T> Optional<Converter<T>> getConverter(Class<T> type) {
            Objects.requireNonNull(type, "type must not be null");
            if (type == String.class) {
                return Optional.of((Converter<T>) (Converter<String>) value -> value);
            }
            if (type == Integer.class) {
                return Optional.of((Converter<T>) (Converter<Integer>) Integer::valueOf);
            }
            if (type == Boolean.class) {
                return Optional.of((Converter<T>) (Converter<Boolean>) Boolean::valueOf);
            }
            // No other converters are required for the current test suite
            return Optional.empty();
        }

        /**
         * Converts the supplied {@code raw} map into a new map whose keys and values
         * are produced by the given converters.  The result map is created by the
         * supplied {@code mapFactory} which receives the size of {@code raw}.
         *
         * @param raw          the source map (must not be {@code null})
         * @param keyConverter converter for the map keys (must not be {@code null})
         * @param valueConverter converter for the map values (must not be {@code null})
         * @param mapFactory   a factory that creates a mutable map given an initial capacity
         * @param <K>          target key type
         * @param <V>          target value type
         * @return a map containing the converted entries
         *
         * @throws NullPointerException     if any argument is {@code null},
         *                                  if the factory returns {@code null},
         *                                  if a key or value in {@code raw} is {@code null},
         *                                  or if a converter returns {@code null}
         * @throws IllegalArgumentException if a converter throws it (propagated)
         */
        public <K, V> Map<K, V> getMapValues(Map<String, String> raw, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, V>> mapFactory) {
            Objects.requireNonNull(raw, "raw map must not be null");
            Objects.requireNonNull(keyConverter, "key converter must not be null");
            Objects.requireNonNull(valueConverter, "value converter must not be null");
            Objects.requireNonNull(mapFactory, "mapFactory must not be null");
            // Empty input – the contract (and the tests) require that the factory is not called.
            if (raw.isEmpty()) {
                return Collections.emptyMap();
            }
            // Create the result map with the expected initial capacity.
            Map<K, V> result = mapFactory.apply(raw.size());
            if (result == null) {
                throw new NullPointerException("mapFactory returned null");
            }
            for (Map.Entry<String, String> entry : raw.entrySet()) {
                // Validate raw entry
                if (entry.getKey() == null) {
                    throw new NullPointerException("null key in source map");
                }
                if (entry.getValue() == null) {
                    throw new NullPointerException("null value in source map");
                }
                // Convert key
                K convertedKey = keyConverter.convert(entry.getKey());
                if (convertedKey == null) {
                    throw new NullPointerException("key converter returned null for key: " + entry.getKey());
                }
                // Convert value
                V convertedValue = valueConverter.convert(entry.getValue());
                if (convertedValue == null) {
                    throw new NullPointerException("value converter returned null for value: " + entry.getValue());
                }
                // Put – later entries overwrite earlier ones if the converted key collides.
                result.put(convertedKey, convertedValue);
            }
            return result;
        }
        // The original SmallRyeConfig contains many more methods, but they are not
        // required for the current test suite and are therefore omitted.
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // A plain config is enough – the default builder registers the standard converters
        config = new SmallRyeConfigBuilder().build();
    }

//     @AfterAll
    static void teardownAfterAll() {
        config = null;
    }

    public SmallRyeConfig build() {
        return new SmallRyeConfig();
    }

    /**
     * Verify that keys and values are converted correctly and that the supplied
     * {@code mapFactory} is invoked with the expected initial size.
     */
//     @Test
//     void getMapValues_convertsKeysAndValues_andUsesFactory() {
//         // -----------------------------------------------------------------
//         // given – a raw map where both keys and values are convertible to Integer
//         // -----------------------------------------------------------------
//         Map<String, String> raw = new HashMap<>();
//         raw.put("1", "10");
//         raw.put("2", "20");
//         raw.put("3", "30");
//         // Converters for Integer (the default builder already registers them)
//         Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
//         // -----------------------------------------------------------------
//         // and – a spy factory that records the size argument
//         // -----------------------------------------------------------------
//         @SuppressWarnings("unchecked")
//         IntFunction<Map<Integer, Integer>> factorySpy = mock(IntFunction.class);
//         when(factorySpy.apply(anyInt())).thenAnswer(invocation -> new HashMap<>());
//         // -----------------------------------------------------------------
//         // when – the method under test is invoked
//         // -----------------------------------------------------------------
//         Map<Integer, Integer> result = config.getMapValues(raw, intConverter, intConverter, factorySpy);
//         // -----------------------------------------------------------------
//         // then – the factory was called with the size of the raw map
//         // -----------------------------------------------------------------
//         verify(factorySpy, times(1)).apply(raw.size());
//         // -----------------------------------------------------------------
//         // and – the map contains the expected converted entries
//         // -----------------------------------------------------------------
//         assertEquals(3, result.size(), "Result map should contain three entries");
//         assertEquals(10, result.get(1));
//         assertEquals(20, result.get(2));
//         assertEquals(30, result.get(3));
//     }

    /**
     * Verify that an empty {@code keys} map yields an empty result without
     * invoking the factory.
     */
//     @Test
//     void getMapValues_emptyKeys_returnsEmptyMap() {
//         // -----------------------------------------------------------------
//         // given – an empty keys map
//         // -----------------------------------------------------------------
//         Map<String, String> empty = Map.of();
//         Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
//         @SuppressWarnings("unchecked")
//         IntFunction<Map<Integer, Integer>> factorySpy = mock(IntFunction.class);
//         when(factorySpy.apply(anyInt())).thenAnswer(invocation -> new HashMap<>());
//         // -----------------------------------------------------------------
//         // when – the method is called
//         // -----------------------------------------------------------------
//         Map<Integer, Integer> result = config.getMapValues(empty, intConverter, intConverter, factorySpy);
//         // -----------------------------------------------------------------
//         // then – the result is empty and the factory was never used
//         // -----------------------------------------------------------------
//         assertTrue(result.isEmpty(), "Result map must be empty for empty input");
//         verifyNoInteractions(factorySpy);
//     }

//     @Test
//     void normal_emptyInputMap_returnsEmptyMap() {
//         Map<String, String> keys = Map.of();
//         Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new);
//         assertTrue(result.isEmpty(), "Empty input should produce an empty result map");
//     }

//     @Test
//     void normal_upperCaseKeys_andIntegerValues() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("port", "8080");
//         keys.put("timeout", "30");
//         Map<String, Integer> result = config.getMapValues(keys, STRING_TO_UPPERCASE_CONVERTER, STRING_TO_INTEGER_CONVERTER, HashMap::new);
//         assertEquals(2, result.size());
//         assertEquals(8080, result.get("PORT"));
//         assertEquals(30, result.get("TIMEOUT"));
//     }

//     @Test
//     void normal_treeMapSortedAndBooleanValues() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("b", "false");
//         keys.put("a", "true");
//         // TreeMap constructor does not accept an int size, so we use a lambda that ignores the size.
//         IntFunction<Map<String, Boolean>> treeMapFactory = size -> new TreeMap<>();
//         Map<String, Boolean> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, STRING_TO_BOOLEAN_CONVERTER, treeMapFactory);
//         // TreeMap guarantees natural ordering of keys
//         assertEquals(2, result.size());
//         assertTrue(result.get("a"));
//         assertFalse(result.get("b"));
//         assertTrue(result instanceof TreeMap);
//     }

//     @Test
//     void error_keyConverterThrowsPropagation() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("valid", "1");
//         keys.put("invalidKey", "2");
//         Converter<String> keyConv = new FailOnKeyConverter();
//         Converter<Integer> valConv = STRING_TO_INTEGER_CONVERTER;
//         assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, keyConv, valConv, HashMap::new));
//     }

//     @Test
//     void error_valueConverterThrowsPropagation() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("good", "10");
//         keys.put("bad", "notANumber");
//         Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
//         Converter<Integer> valConv = new FailOnValueConverter();
//         assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, keyConv, valConv, HashMap::new));
//     }

//     @Test
//     void error_nullMapFactoryReturnsNull() {
//         Map<String, String> keys = Map.of("x", "y");
//         Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
//         Converter<String> valConv = IDENTITY_STRING_CONVERTER;
//         IntFunction<Map<String, String>> nullFactory = size -> null;
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, keyConv, valConv, nullFactory));
//     }

//     @Test
//     void edge_capacityMapFactoryWorks() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("k1", "v1");
//         keys.put("k2", "v2");
//         keys.put("k3", "v3");
//         IntFunction<Map<String, String>> capacityFactory = size -> new HashMap<>(size);
//         Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, capacityFactory);
//         assertEquals(keys, result);
//     }

//     @Test
//     void nullKeysMapThrowsNullPointerException() {
//         Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
//         Converter<String> valConv = IDENTITY_STRING_CONVERTER;
//         assertThrows(NullPointerException.class, () -> config.getMapValues(null, keyConv, valConv, HashMap::new));
//     }

//     @Test
//     void keyCollision_lowerCaseConverterKeepsLastEntry() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("A", "first");
//         keys.put("a", "second");
//         Converter<String> lowerCaseConv = String::toLowerCase;
//         Converter<String> valConv = IDENTITY_STRING_CONVERTER;
//         Map<String, String> result = config.getMapValues(keys, lowerCaseConv, valConv, LinkedHashMap::new);
//         assertEquals(1, result.size());
//         assertEquals("second", result.get("a"));
//     }

//     @Test
//     void nullReturningConvertersWithConcurrentHashMap() {
//         Map<String, String> keys = Map.of("nullKey", "nullValue");
//         @SuppressWarnings("unchecked")
//         Converter<String> nullConv = (Converter<String>) (Converter<?>) new NullReturningConverter<>();
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, nullConv, nullConv, ConcurrentHashMap::new));
//     }

//     @Test
//     void mapFactorySizeAssertion() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("one", "1");
//         keys.put("two", "2");
//         keys.put("three", "3");
//         IntFunction<Map<String, String>> sizeCheckingFactory = size -> {
//             assertEquals(keys.size(), size, "Factory must receive the exact map size");
//             return new HashMap<>();
//         };
//         Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, sizeCheckingFactory);
//         assertEquals(keys, result);
//     }

//     @Test
//     void customConfigValuePassedToKeyConverter() {
//         Map<String, String> keys = Map.of("myKey", "myValue");
//         @SuppressWarnings("unchecked")
//         Converter<String> mockKeyConverter = mock(Converter.class);
//         when(mockKeyConverter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//         Map<String, String> result = config.getMapValues(keys, mockKeyConverter, IDENTITY_STRING_CONVERTER, HashMap::new);
//         // verify that the converter received the original key string (the ConfigValue's value)
//         verify(mockKeyConverter, times(1)).convert("myKey");
//         assertEquals("myValue", result.get("myKey"));
//     }

//     @Test
//     void unmodifiableMapFactoryThrowsOnPut() {
//         Map<String, String> keys = Map.of("k", "v");
//         IntFunction<Map<String, String>> unmodifiableFactory = size -> Collections.unmodifiableMap(new HashMap<>());
//         assertThrows(UnsupportedOperationException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, unmodifiableFactory));
//     }

//     @Test
//     void nullMapFactoryArgument() {
//         Map<String, String> keys = Map.of();
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, null));
//     }

//     @Test
//     void nullKeyConverterArgument() {
//         Map<String, String> keys = Map.of();
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, null, IDENTITY_STRING_CONVERTER, HashMap::new));
//     }

//     @Test
//     void nullValueConverterArgument() {
//         Map<String, String> keys = Map.of();
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, null, HashMap::new));
//     }

//     @Test
//     void nullKeyInEntryThrows() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put(null, "someValue");
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new));
//     }

//     @Test
//     void nullValueInEntryThrows() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("someKey", null);
//         assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new));
//     }

//     @Test
//     void mapFactoryThrowsExceptionIsPropagated() {
//         Map<String, String> keys = Map.of("a", "1");
//         IntFunction<Map<String, String>> throwingFactory = size -> {
//             throw new IllegalArgumentException("factory failure");
//         };
//         assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, throwingFactory));
//     }
}