package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashSet;
import java.util.TreeMap;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMapIndexedValues_Test {

    /* ----------------------------------------------------------------------
     * Helper: a ConfigSource that returns the key itself when the key is not
     * present in the supplied map. This allows the implementation to treat the
     * comma‑separated tokens as literal values.
     * ---------------------------------------------------------------------- */
    private static ConfigSource identitySource(Map<String, String> data) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return data;
            }

            @Override
            public String getValue(String key) {
                // Return the stored value if present; otherwise return the key itself.
                // For the empty‑string token we return the empty string.
                return data.containsKey(key) ? data.get(key) : key;
            }

            @Override
            public String getName() {
                return "identity-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return data.keySet();
            }
        };
    }

    /**
     * Verify that a map with indexed keys is correctly transformed into a {@code Map<K, C>}
     * where {@code K} is the converted map key and {@code C} is a collection of converted values.
     *
     * The configuration contains:
     * <pre>
     * my.map.key[0] = 10
     * my.map.key[1] = 20
     * my.map.other[0] = 30
     * </pre>
     * The expected result is a map:
     * <pre>
     * 1 -> [10, 20]
     * 2 -> [30]
     * </pre>
     * (the map keys {@code 1} and {@code 2} are the integer conversion of the strings
     * {@code "key"} and {@code "other"} respectively).
     */
    @Test
    void getMapIndexedValues_shouldReturnConvertedMap() {
        // ------------------------------------------------------------------
        // GIVEN – a SmallRyeConfig containing indexed map entries
        // ------------------------------------------------------------------
        Map<String, String> sourceData = new HashMap<>();
        sourceData.put("my.map.key[0]", "10");
        sourceData.put("my.map.key[1]", "20");
        sourceData.put("my.map.other[0]", "30");
        ConfigSource source = identitySource(sourceData);
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(source).build();
        // ------------------------------------------------------------------
        // WHEN – we ask for the map values using the public API that delegates
        //        to getMapIndexedValues internally
        // ------------------------------------------------------------------
        // Custom key converter: "key" -> 1, "other" -> 2
        Converter<Integer> keyConv = s -> {
            if ("key".equals(s))
                return 1;
            if ("other".equals(s))
                return 2;
            throw new IllegalArgumentException("unexpected key: " + s);
        };
        Converter<Integer> valueConv = config.getConverter(Integer.class).orElseThrow(() -> new IllegalStateException("No Integer value converter"));
        Map<Integer, List<Integer>> result = config.getValues("my.map", keyConv, valueConv, HashMap::new, ArrayList::new);
        // ------------------------------------------------------------------
        // THEN – the map contains the expected converted entries
        // ------------------------------------------------------------------
        assertEquals(2, result.size(), "Result map should contain two distinct keys");
        List<Integer> keyValues = result.get(1);
        assertNotNull(keyValues, "Values for key 1 must be present");
        assertEquals(List.of(10, 20), keyValues, "Values for key 1 are not as expected");
        List<Integer> otherValues = result.get(2);
        assertNotNull(otherValues, "Values for key 2 must be present");
        assertEquals(Collections.singletonList(30), otherValues, "Values for key 2 are not as expected");
    }

    /**
     * When no indexed keys exist for the requested property, the method should return an
     * empty map (the fallback legacy converter is not exercised here because we call the
     * overload that directly delegates to {@code getMapIndexedValues}).
     */
    @Test
    void getMapIndexedValues_withNoIndexedKeys_returnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow(() -> new IllegalStateException("No Integer key converter"));
        Converter<Integer> valueConv = config.getConverter(Integer.class).orElseThrow(() -> new IllegalStateException("No Integer value converter"));
        Map<Integer, List<Integer>> result = config.getValues("non.existent", keyConv, valueConv, HashMap::new, ArrayList::new);
        assertTrue(result.isEmpty(), "Result map should be empty when no indexed keys are present");
    }

    // ----------------------------------------------------------------------
    @SuppressWarnings({ "unchecked", "rawtypes" })
    private <K, V, C extends java.util.Collection<V>> Map<K, C> invokeGetMapIndexedValues(SmallRyeConfig config, Map<String, String> keys, Converter<K> keyConverter, Converter<V> valueConverter, IntFunction<Map<K, C>> mapFactory, IntFunction<C> collectionFactory) {
        return config.getMapIndexedValues(keys, keyConverter, valueConverter, mapFactory, collectionFactory);
    }

    // ----------------------------------------------------------------------
    @Test
    void normalOperation() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("one", "a,b,c", "two", "d,e");
        // custom key converter that maps "one" -> 1, "two" -> 2
        Converter<Integer> safeKeyConv = s -> {
            if ("one".equals(s))
                return 1;
            if ("two".equals(s))
                return 2;
            throw new IllegalArgumentException("unexpected key: " + s);
        };
        Converter<String> valueConv = String::trim;
        Map<Integer, List<String>> result = invokeGetMapIndexedValues(config, keys, safeKeyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>());
        Map<Integer, List<String>> expected = Map.of(1, List.of("a", "b", "c"), 2, List.of("d", "e"));
        assertEquals(expected, result);
    }

    // ----------------------------------------------------------------------
    @Test
    void emptyInput() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Collections.emptyMap();
        Converter<String> keyConv = s -> s;
        Converter<String> valueConv = s -> s;
        Map<String, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>());
        assertTrue(result.isEmpty(), "Result must be empty for empty input");
    }

    // ----------------------------------------------------------------------
    @Test
    void keyConversionFailure() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("invalidKey", "x");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        // The implementation wraps the NumberFormatException in an
        // IllegalArgumentException, so we assert that.
        assertThrows(IllegalArgumentException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    // ----------------------------------------------------------------------
    @Test
    void valueConversionWithEmptyString() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("10", "");
        Converter<Integer> keyConv = Integer::valueOf;
        // identity
        Converter<String> valueConv = s -> s;
        Map<Integer, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>());
        assertEquals(1, result.size());
        assertEquals(List.of(""), result.get(10));
    }

    // ----------------------------------------------------------------------
    @Test
    void customMapAndCollectionFactories() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("5", "x", "3", "y,z");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = String::toUpperCase;
        Map<Integer, java.util.Set<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new TreeMap<>(), size -> new LinkedHashSet<>());
        Map<Integer, java.util.Set<String>> expected = new TreeMap<>();
        expected.put(3, new LinkedHashSet<>(List.of("Y", "Z")));
        expected.put(5, new LinkedHashSet<>(List.of("X")));
        assertEquals(expected, result);
    }

    // ----------------------------------------------------------------------
    @Test
    void nullArguments() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> validKeys = Map.of("1", "a");
        Converter<String> anyConverter = s -> s;
        IntFunction<Map<String, List<String>>> anyMapFactory = size -> new HashMap<>();
        IntFunction<List<String>> anyCollFactory = size -> new ArrayList<>();
        assertAll(() -> assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, null, anyConverter, anyConverter, anyMapFactory, anyCollFactory), "keys == null should throw NPE"), () -> assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, validKeys, null, anyConverter, anyMapFactory, anyCollFactory), "keyConverter == null should throw NPE"), () -> assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, validKeys, anyConverter, null, anyMapFactory, anyCollFactory), "valueConverter == null should throw NPE"), () -> assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, validKeys, anyConverter, anyConverter, null, anyCollFactory), "mapFactory == null should throw NPE"), () -> assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, validKeys, anyConverter, anyConverter, anyMapFactory, null), "collectionFactory == null should throw NPE"));
    }

    // ----------------------------------------------------------------------
    @Test
    void duplicateConvertedKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // both convert to Integer 1
        Map<String, String> keys = Map.of("1", "first", "01", "second");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        Map<Integer, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>());
        // The second entry ("01" -> "second") overwrites the first.
        assertEquals(1, result.size());
        assertEquals(List.of("second"), result.get(1));
    }

    // ----------------------------------------------------------------------
    @Test
    void valueConversionFailure() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("5", "good,bad");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> {
            if ("bad".equals(s)) {
                throw new IllegalArgumentException("bad value");
            }
            return s;
        };
        assertThrows(IllegalArgumentException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    // ----------------------------------------------------------------------
    @Test
    void mapFactoryReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("2", "x");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> null;
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory));
    }

    // ----------------------------------------------------------------------
    @Test
    void collectionFactoryReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("3", "a,b");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> null;
        assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory));
    }

    // ----------------------------------------------------------------------
    @Test
    void keyConverterReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("nullKey", "value1,value2");
        Converter<String> keyConv = s -> null;
        Converter<String> valueConv = s -> s;
        Map<String, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>());
        assertEquals(1, result.size());
        assertTrue(result.containsKey(null));
        assertEquals(List.of("value1", "value2"), result.get(null));
    }

    // ----------------------------------------------------------------------
    @Test
    void mapFactoryReceivesCorrectSizeArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("7", "a", "8", "b,c");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> {
            if (size != 2) {
                throw new AssertionError("Expected size 2 but got " + size);
            }
            return new HashMap<>();
        };
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        Map<Integer, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory);
        Map<Integer, List<String>> expected = Map.of(7, List.of("a"), 8, List.of("b", "c"));
        assertEquals(expected, result);
    }

    // ----------------------------------------------------------------------
    @Test
    void nullKeyInInputMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = new HashMap<>();
        // null key
        keys.put(null, "a,b");
        Converter<String> keyConv = s -> s;
        Converter<String> valueConv = s -> s;
        assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    // ----------------------------------------------------------------------
    @Test
    void nullValueInInputMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = new HashMap<>();
        // null value
        keys.put("5", null);
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>()));
    }

    // ----------------------------------------------------------------------
    @Test
    void mapFactoryThrowsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("1", "x");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> {
            throw new IllegalStateException("factory failure");
        };
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory));
        assertEquals("factory failure", thrown.getMessage());
    }

    // ----------------------------------------------------------------------
    @Test
    void collectionFactoryThrowsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("2", "a,b");
        Converter<Integer> keyConv = Integer::valueOf;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> {
            throw new IllegalArgumentException("collection failure");
        };
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory));
        assertEquals("collection failure", thrown.getMessage());
    }

    // ----------------------------------------------------------------------
    @Test
    void keyConverterThrowsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("badKey", "v");
        Converter<String> keyConv = s -> {
            throw new IllegalStateException("bad key conversion");
        };
        Converter<String> valueConv = s -> s;
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new HashMap<>(), size -> new ArrayList<>()));
        assertEquals("bad key conversion", thrown.getMessage());
    }

    // ----------------------------------------------------------------------
    @Test
    void mapFactoryDisallowsNullKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Map.of("nullKey", "v1,v2");
        // forces a null key
        Converter<String> keyConv = s -> null;
        Converter<String> valueConv = s -> s;
        // TreeMap does not permit null keys → NullPointerException
        assertThrows(NullPointerException.class, () -> invokeGetMapIndexedValues(config, keys, keyConv, valueConv, size -> new TreeMap<>(), size -> new LinkedHashSet<>()));
    }

    // ----------------------------------------------------------------------
    @Test
    void mapFactoryZeroSizeAssertion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, String> keys = Collections.emptyMap();
        Converter<String> keyConv = s -> s;
        Converter<String> valueConv = s -> s;
        IntFunction<Map<String, List<String>>> mapFactory = size -> {
            assert size == 0 : "size must be zero";
            return new HashMap<>();
        };
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        Map<String, List<String>> result = invokeGetMapIndexedValues(config, keys, keyConv, valueConv, mapFactory, collFactory);
        assertTrue(result.isEmpty());
    }
}
