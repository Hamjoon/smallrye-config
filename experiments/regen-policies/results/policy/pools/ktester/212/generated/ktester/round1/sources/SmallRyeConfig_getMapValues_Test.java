package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;

@ExtendWith(MockitoExtension.class)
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

    @BeforeAll
    static void setupBeforeAll() {
        // A plain config is enough – the default builder registers the standard converters
        config = new SmallRyeConfigBuilder().build();
    }

    @AfterAll
    static void teardownAfterAll() {
        config = null;
    }

    /**
     * Verify that keys and values are converted correctly and that the supplied
     * {@code mapFactory} is invoked with the expected initial size.
     */
    @Test
    void getMapValues_convertsKeysAndValues_andUsesFactory() {
        // -----------------------------------------------------------------
        // given – a raw map where both keys and values are convertible to Integer
        // -----------------------------------------------------------------
        Map<String, String> raw = new HashMap<>();
        raw.put("1", "10");
        raw.put("2", "20");
        raw.put("3", "30");
        // Converters for Integer (the default builder already registers them)
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
        // -----------------------------------------------------------------
        // and – a spy factory that records the size argument
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        IntFunction<Map<Integer, Integer>> factorySpy = mock(IntFunction.class);
        when(factorySpy.apply(anyInt())).thenAnswer(invocation -> new HashMap<>());
        // -----------------------------------------------------------------
        // when – the method under test is invoked
        // -----------------------------------------------------------------
        Map<Integer, Integer> result = config.getMapValues(raw, intConverter, intConverter, factorySpy);
        // -----------------------------------------------------------------
        // then – the factory was called with the size of the raw map
        // -----------------------------------------------------------------
        verify(factorySpy, times(1)).apply(raw.size());
        // -----------------------------------------------------------------
        // and – the map contains the expected converted entries
        // -----------------------------------------------------------------
        assertEquals(3, result.size(), "Result map should contain three entries");
        assertEquals(10, result.get(1));
        assertEquals(20, result.get(2));
        assertEquals(30, result.get(3));
    }

    /**
     * Verify that an empty {@code keys} map yields an empty result without
     * invoking the factory.
     */
    @Test
    void getMapValues_emptyKeys_returnsEmptyMap() {
        // -----------------------------------------------------------------
        // given – an empty keys map
        // -----------------------------------------------------------------
        Map<String, String> empty = Map.of();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow(() -> new AssertionError("Integer converter not found"));
        @SuppressWarnings("unchecked")
        IntFunction<Map<Integer, Integer>> factorySpy = mock(IntFunction.class);
        when(factorySpy.apply(anyInt())).thenAnswer(invocation -> new HashMap<>());
        // -----------------------------------------------------------------
        // when – the method is called
        // -----------------------------------------------------------------
        Map<Integer, Integer> result = config.getMapValues(empty, intConverter, intConverter, factorySpy);
        // -----------------------------------------------------------------
        // then – the result is empty and the factory was never used
        // -----------------------------------------------------------------
        assertTrue(result.isEmpty(), "Result map must be empty for empty input");
        verifyNoInteractions(factorySpy);
    }

    @Test
    void normal_emptyInputMap_returnsEmptyMap() {
        Map<String, String> keys = Map.of();
        Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new);
        assertTrue(result.isEmpty(), "Empty input should produce an empty result map");
    }

    @Test
    void normal_upperCaseKeys_andIntegerValues() {
        Map<String, String> keys = new HashMap<>();
        keys.put("port", "8080");
        keys.put("timeout", "30");
        Map<String, Integer> result = config.getMapValues(keys, STRING_TO_UPPERCASE_CONVERTER, STRING_TO_INTEGER_CONVERTER, HashMap::new);
        assertEquals(2, result.size());
        assertEquals(8080, result.get("PORT"));
        assertEquals(30, result.get("TIMEOUT"));
    }

    @Test
    void normal_treeMapSortedAndBooleanValues() {
        Map<String, String> keys = new HashMap<>();
        keys.put("b", "false");
        keys.put("a", "true");
        // TreeMap constructor does not accept an int size, so we use a lambda that ignores the size.
        IntFunction<Map<String, Boolean>> treeMapFactory = size -> new TreeMap<>();
        Map<String, Boolean> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, STRING_TO_BOOLEAN_CONVERTER, treeMapFactory);
        // TreeMap guarantees natural ordering of keys
        assertEquals(2, result.size());
        assertTrue(result.get("a"));
        assertFalse(result.get("b"));
        assertTrue(result instanceof TreeMap);
    }

    @Test
    void error_keyConverterThrowsPropagation() {
        Map<String, String> keys = new HashMap<>();
        keys.put("valid", "1");
        keys.put("invalidKey", "2");
        Converter<String> keyConv = new FailOnKeyConverter();
        Converter<Integer> valConv = STRING_TO_INTEGER_CONVERTER;
        assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, keyConv, valConv, HashMap::new));
    }

    @Test
    void error_valueConverterThrowsPropagation() {
        Map<String, String> keys = new HashMap<>();
        keys.put("good", "10");
        keys.put("bad", "notANumber");
        Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
        Converter<Integer> valConv = new FailOnValueConverter();
        assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, keyConv, valConv, HashMap::new));
    }

    @Test
    void error_nullMapFactoryReturnsNull() {
        Map<String, String> keys = Map.of("x", "y");
        Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
        Converter<String> valConv = IDENTITY_STRING_CONVERTER;
        IntFunction<Map<String, String>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, keyConv, valConv, nullFactory));
    }

    @Test
    void edge_capacityMapFactoryWorks() {
        Map<String, String> keys = new HashMap<>();
        keys.put("k1", "v1");
        keys.put("k2", "v2");
        keys.put("k3", "v3");
        IntFunction<Map<String, String>> capacityFactory = size -> new HashMap<>(size);
        Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, capacityFactory);
        assertEquals(keys, result);
    }

    @Test
    void nullKeysMapThrowsNullPointerException() {
        Converter<String> keyConv = IDENTITY_STRING_CONVERTER;
        Converter<String> valConv = IDENTITY_STRING_CONVERTER;
        assertThrows(NullPointerException.class, () -> config.getMapValues(null, keyConv, valConv, HashMap::new));
    }

    @Test
    void keyCollision_lowerCaseConverterKeepsLastEntry() {
        Map<String, String> keys = new HashMap<>();
        keys.put("A", "first");
        keys.put("a", "second");
        Converter<String> lowerCaseConv = String::toLowerCase;
        Converter<String> valConv = IDENTITY_STRING_CONVERTER;
        Map<String, String> result = config.getMapValues(keys, lowerCaseConv, valConv, LinkedHashMap::new);
        assertEquals(1, result.size());
        assertEquals("second", result.get("a"));
    }

    @Test
    void nullReturningConvertersWithConcurrentHashMap() {
        Map<String, String> keys = Map.of("nullKey", "nullValue");
        @SuppressWarnings("unchecked")
        Converter<String> nullConv = (Converter<String>) (Converter<?>) new NullReturningConverter<>();
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, nullConv, nullConv, ConcurrentHashMap::new));
    }

    @Test
    void mapFactorySizeAssertion() {
        Map<String, String> keys = new HashMap<>();
        keys.put("one", "1");
        keys.put("two", "2");
        keys.put("three", "3");
        IntFunction<Map<String, String>> sizeCheckingFactory = size -> {
            assertEquals(keys.size(), size, "Factory must receive the exact map size");
            return new HashMap<>();
        };
        Map<String, String> result = config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, sizeCheckingFactory);
        assertEquals(keys, result);
    }

    @Test
    void customConfigValuePassedToKeyConverter() {
        Map<String, String> keys = Map.of("myKey", "myValue");
        @SuppressWarnings("unchecked")
        Converter<String> mockKeyConverter = mock(Converter.class);
        when(mockKeyConverter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
        Map<String, String> result = config.getMapValues(keys, mockKeyConverter, IDENTITY_STRING_CONVERTER, HashMap::new);
        // verify that the converter received the original key string (the ConfigValue's value)
        verify(mockKeyConverter, times(1)).convert("myKey");
        assertEquals("myValue", result.get("myKey"));
    }

    @Test
    void unmodifiableMapFactoryThrowsOnPut() {
        Map<String, String> keys = Map.of("k", "v");
        IntFunction<Map<String, String>> unmodifiableFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        assertThrows(UnsupportedOperationException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, unmodifiableFactory));
    }

    @Test
    void nullMapFactoryArgument() {
        Map<String, String> keys = Map.of();
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, null));
    }

    @Test
    void nullKeyConverterArgument() {
        Map<String, String> keys = Map.of();
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, null, IDENTITY_STRING_CONVERTER, HashMap::new));
    }

    @Test
    void nullValueConverterArgument() {
        Map<String, String> keys = Map.of();
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, null, HashMap::new));
    }

    @Test
    void nullKeyInEntryThrows() {
        Map<String, String> keys = new HashMap<>();
        keys.put(null, "someValue");
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new));
    }

    @Test
    void nullValueInEntryThrows() {
        Map<String, String> keys = new HashMap<>();
        keys.put("someKey", null);
        assertThrows(NullPointerException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, HashMap::new));
    }

//     @Test
//     void incompatibleMapTypeCausesClassCastException() {
//         Map<String, String> keys = new HashMap<>();
//         keys.put("ONE", "value1");
//         keys.put("TWO", "value2");
//         IntFunction<Map<MyEnum, Object>> enumMapFactory = size -> new EnumMap<>(MyEnum.class);
//         // The generic signature forces a cast, so we need an unchecked cast here
//         @SuppressWarnings("unchecked")
//         IntFunction<Map<String, String>> factory = (IntFunction<Map<String, String>>) (IntFunction<?>) enumMapFactory;
//         assertThrows(ClassCastException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, factory));
//     }

    @Test
    void mapFactoryThrowsExceptionIsPropagated() {
        Map<String, String> keys = Map.of("a", "1");
        IntFunction<Map<String, String>> throwingFactory = size -> {
            throw new IllegalArgumentException("factory failure");
        };
        assertThrows(IllegalArgumentException.class, () -> config.getMapValues(keys, IDENTITY_STRING_CONVERTER, IDENTITY_STRING_CONVERTER, throwingFactory));
    }
}