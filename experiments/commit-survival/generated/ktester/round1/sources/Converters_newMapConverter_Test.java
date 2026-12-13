package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.IntFunction;
import java.util.stream.Stream;
import org.junit.jupiter.api.function.Executable;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.eclipse.microprofile.config.spi.ConfigSource;
// <-- added import
import java.util.Set;

@ExtendWith(MockitoExtension.class)
class Converters_newMapConverter_Test {

    /**
     * Simple {@link ConfigSource} implementation used only for the tests in this class.
     */
    private static class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private KeyValuesConfigSource(Map<String, String> properties) {
            this.properties = Collections.unmodifiableMap(new HashMap<>(properties));
        }

        static ConfigSource config(String... keyValues) {
            Map<String, String> map = new HashMap<>();
            for (int i = 0; i < keyValues.length; i += 2) {
                map.put(keyValues[i], keyValues[i + 1]);
            }
            return new KeyValuesConfigSource(map);
        }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String key) {
            return properties.get(key);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            // Default ordinal for test sources
            return 100;
        }

        // *** Added method to satisfy ConfigSource contract ***
        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Helper that builds a {@link SmallRyeConfig} from an array of
     * {@code key, value, key, value, ...}.
     */
    private static SmallRyeConfig buildConfig(String... keyValues) {
        return new SmallRyeConfigBuilder().addDefaultSources().withSources(KeyValuesConfigSource.config(keyValues)).build();
    }

    /**
     * Creates a map converter using the supplied key/value converters and map factory.
     */
    private static <K, V> Converter<Map<K, V>> mapConverter(Converter<? extends K> keyConv, Converter<? extends V> valueConv, IntFunction<Map<K, V>> factory) {
        return Converters.newMapConverter(keyConv, valueConv, factory);
    }

    /**
     * Returns the {@code ConfigException} class name used by SmallRye.
     * The actual class is package‑private, therefore we compare by name.
     */
    private static boolean isConfigException(Throwable t) {
        return t.getClass().getName().endsWith("ConfigException");
    }

    private static Stream<Arguments> simpleSuccessProvider() {
        return Stream.of(Arguments.of("Converts a comma‑separated list of key=value pairs", "a=1,b=2,c=3", mapOf("a", "1", "b", "2", "c", "3")), Arguments.of("Empty input string should yield an empty map", "", Collections.emptyMap()));
    }

    private static Map<String, String> mapOf(Object... keyVals) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < keyVals.length; i += 2) {
            map.put(String.valueOf(keyVals[i]), String.valueOf(keyVals[i + 1]));
        }
        return map;
    }

    @Test
    void mapConverters() {
        // configuration values: empty map, missing map, and two valid maps
        SmallRyeConfig config = buildConfig("empty.map", "", "one.map", "k1=v1", "two.map", "k1=v1,,k2=v2,,");
        // a map converter that creates a HashMap and uses the implicit String converters
        Converter<Map<String, String>> conv = Converters.newMapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        // empty value – should behave like other collection converters and throw
        assertThrows(NoSuchElementException.class, () -> config.getValue("empty.map", conv));
        // missing key – also throws
        assertThrows(NoSuchElementException.class, () -> config.getValue("missing.map", conv));
        // valid maps
        Map<String, String> expectedOne = Collections.singletonMap("k1", "v1");
        Map<String, String> expectedTwo = new HashMap<>();
        expectedTwo.put("k1", "v1");
        expectedTwo.put("k2", "v2");
        assertEquals(expectedOne, config.getValue("one.map", conv));
        assertEquals(expectedTwo, config.getValue("two.map", conv));
        // ---- empty‑value variant -------------------------------------------------
        Converter<Map<String, String>> convEmpty = Converters.newEmptyValueConverter(conv, Collections.emptyMap());
        assertEquals(Collections.emptyMap(), config.getValue("empty.map", convEmpty));
        assertEquals(Collections.emptyMap(), config.getValue("missing.map", convEmpty));
        assertEquals(expectedOne, config.getValue("one.map", convEmpty));
        assertEquals(expectedTwo, config.getValue("two.map", convEmpty));
        // ---- optional variant ----------------------------------------------------
        Converter<Optional<Map<String, String>>> convOptional = Converters.newOptionalConverter(conv);
        assertFalse(config.getValue("empty.map", convOptional).isPresent());
        assertFalse(config.getValue("missing.map", convOptional).isPresent());
        assertEquals(expectedOne, config.getValue("one.map", convOptional).orElse(null));
        assertEquals(expectedTwo, config.getValue("two.map", convOptional).orElse(null));
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("simpleSuccessProvider")
    void simpleSuccessfulConversion(String description, String input, Map<String, String> expected) {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<String, String> result = conv.convert(input);
        assertEquals(expected, result);
    }

    @Test
    void nullInputReturnsNull() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        assertNull(conv.convert(null));
    }

    @Test
    void malformedEntryMissingEqualsThrowsConfigException() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Executable exec = () -> conv.convert("key1=value1,malformedEntry,key2=value2");
        RuntimeException ex = assertThrows(RuntimeException.class, exec);
        assertTrue(isConfigException(ex), "Expected a ConfigException, got: " + ex);
    }

    @Test
    void leadingCommaCreatesEmptyEntry() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Executable exec = () -> conv.convert(",a=1,b=2");
        RuntimeException ex = assertThrows(RuntimeException.class, exec);
        assertTrue(isConfigException(ex));
    }

    @Test
    void trailingCommaCreatesEmptyEntry() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Executable exec = () -> conv.convert("a=1,b=2,");
        RuntimeException ex = assertThrows(RuntimeException.class, exec);
        assertTrue(isConfigException(ex));
    }

    @Test
    void consecutiveCommasCreateEmptyEntry() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Executable exec = () -> conv.convert("a=1,,b=2");
        RuntimeException ex = assertThrows(RuntimeException.class, exec);
        assertTrue(isConfigException(ex));
    }

    @Test
    void keyConversionFailurePropagatesNumberFormatException() {
        Converter<Map<Integer, String>> conv = mapConverter(Converters.getImplicitConverter(Integer.class), Converters.getImplicitConverter(String.class), HashMap::new);
        assertThrows(NumberFormatException.class, () -> conv.convert("notAnInt=10"));
    }

    @Test
    void valueConversionFailurePropagatesNumberFormatException() {
        Converter<Map<String, Integer>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(Integer.class), HashMap::new);
        assertThrows(NumberFormatException.class, () -> conv.convert("10=notAnInt"));
    }

    @Test
    void emptyKeyWithIntegerKeyConverterThrowsNumberFormatException() {
        Converter<Map<Integer, String>> conv = mapConverter(Converters.getImplicitConverter(Integer.class), Converters.getImplicitConverter(String.class), HashMap::new);
        assertThrows(NumberFormatException.class, () -> conv.convert("=10"));
    }

    @Test
    void treeMapFactoryProducesSortedMap() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), size -> new TreeMap<>());
        Map<String, String> result = conv.convert("c=3,b=2,a=1");
        assertTrue(result instanceof TreeMap, "Expected a TreeMap");
        assertEquals(mapOf("a", "1", "b", "2", "c", "3"), result);
    }

    @Test
    void linkedHashMapFactoryPreservesInsertionOrder() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), LinkedHashMap::new);
        Map<String, String> result = conv.convert("b=2,a=1,c=3");
        assertTrue(result instanceof LinkedHashMap, "Expected a LinkedHashMap");
        // Verify order by iterating over entry set
        String[] expectedOrder = { "b", "a", "c" };
        int idx = 0;
        for (String key : result.keySet()) {
            assertEquals(expectedOrder[idx++], key);
        }
    }

    @Test
    void unmodifiableMapFactoryLeadsToUnsupportedOperationException() {
        IntFunction<Map<String, String>> unmodifiableFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), unmodifiableFactory);
        assertThrows(UnsupportedOperationException.class, () -> conv.convert("x=1,y=2"));
    }

    @Test
    void mapFactoryReturningNullCausesNullPointerException() {
        IntFunction<Map<String, String>> nullFactory = size -> null;
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), nullFactory);
        assertThrows(NullPointerException.class, () -> conv.convert("a=1,b=2"));
    }

    @Test
    void mapFactoryThrowingExceptionPropagatesIt() {
        IntFunction<Map<String, String>> explodingFactory = size -> {
            throw new IllegalStateException("Factory exploded");
        };
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), explodingFactory);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> conv.convert("x=10,y=20"));
        assertEquals("Factory exploded", ex.getMessage());
    }

    @Test
    void duplicateKeysLastOneWins() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<String, String> result = conv.convert("key=first,key=second");
        assertEquals(mapOf("key", "second"), result);
    }

    @Test
    void whitespaceIsTrimmedByDefaultStringConverters() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<String, String> result = conv.convert(" a = 1 , b= 2 ,c=3 ");
        assertEquals(mapOf("a", "1", "b", "2", "c", "3"), result);
    }

    @Test
    void integerKeyWithWhitespaceIsTrimmed() {
        Converter<Map<Integer, String>> conv = mapConverter(Converters.getImplicitConverter(Integer.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<Integer, String> result = conv.convert("  10 = ten , 20= twenty ");
        assertEquals(2, result.size());
        assertEquals("ten", result.get(10));
        assertEquals("twenty", result.get(20));
    }

    @Test
    void emptyValueIsAcceptedAsEmptyString() {
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<String, String> result = conv.convert("key1=,key2=value2");
        assertEquals(mapOf("key1", "", "key2", "value2"), result);
    }

    @Test
    void nullKeyConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newMapConverter(null, Converters.getImplicitConverter(String.class), HashMap::new));
    }

    @Test
    void nullValueConverterThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newMapConverter(Converters.getImplicitConverter(String.class), null, HashMap::new));
    }

    @Test
    void nullMapFactoryThrowsNPE() {
        assertThrows(NullPointerException.class, () -> Converters.newMapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(String.class), null));
    }

    @Test
    void nullKeyInsertionIntoTreeMapThrowsNPE() {
        // Key converter that returns null for any input
        Converter<String> nullKeyConv = s -> null;
        Converter<Map<String, String>> conv = mapConverter(nullKeyConv, Converters.getImplicitConverter(String.class), size -> new TreeMap<>());
        assertThrows(NullPointerException.class, () -> conv.convert("=emptyKey"));
    }

    @Test
    void nullValueInsertionIntoConcurrentHashMapThrowsNPE() {
        // Value converter that returns null for any input
        Converter<String> nullValueConv = s -> null;
        Converter<Map<String, String>> conv = mapConverter(Converters.getImplicitConverter(String.class), nullValueConv, ConcurrentHashMap::new);
        assertThrows(NullPointerException.class, () -> conv.convert("key="));
    }

    @Test
    void integerKeyConversionSucceeds() {
        Converter<Map<Integer, String>> conv = mapConverter(Converters.getImplicitConverter(Integer.class), Converters.getImplicitConverter(String.class), HashMap::new);
        Map<Integer, String> result = conv.convert("1=one,2=two,3=three");
        assertEquals(3, result.size());
        assertEquals("one", result.get(1));
        assertEquals("two", result.get(2));
        assertEquals("three", result.get(3));
    }

    @Test
    void integerValueConversionSucceeds() {
        Converter<Map<String, Integer>> conv = mapConverter(Converters.getImplicitConverter(String.class), Converters.getImplicitConverter(Integer.class), HashMap::new);
        Map<String, Integer> result = conv.convert("one=1,two=2,three=3");
        assertEquals(3, result.size());
        assertEquals(Integer.valueOf(1), result.get("one"));
        assertEquals(Integer.valueOf(2), result.get("two"));
        assertEquals(Integer.valueOf(3), result.get("three"));
    }
}
