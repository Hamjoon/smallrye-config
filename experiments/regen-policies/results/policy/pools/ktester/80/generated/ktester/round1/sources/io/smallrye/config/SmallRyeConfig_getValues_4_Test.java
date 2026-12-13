package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.*;
import io.smallrye.config.common.MapBackedConfigSource;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import org.eclipse.microprofile.config.spi.ConfigSource;
// added import
// import org.eclipse.microprofile.config.spi.ConfigException;

class SmallRyeConfig_getValues_4_Test {

    private SmallRyeConfig config;

    /**
     * Simple {@link Converter} implementation that returns the upper‑cased version
     * of the supplied string. Used to verify that a custom key converter is honoured.
     */
    private static class UpperCaseStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value == null ? null : value.toUpperCase();
        }
    }

    /**
     * Identity converter for {@code String}. Used in many tests where a
     * custom implementation is clearer than the built‑in one.
     */
    private static class IdentityStringConverter implements Converter<String> {

        @Override
        public String convert(String value) {
            return value;
        }
    }

    /**
     * Very small {@link ConfigSource} implementation used only for the tests.
     */
    private static class SimpleConfigSource implements ConfigSource {

        private final Map<String, String> props;

        private final String name = "testSource";

        SimpleConfigSource(Map<String, String> map) {
            this.props = new HashMap<>(map);
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(props);
        }

        @Override
        public String getValue(String key) {
            return props.get(key);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return 100;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(props.keySet());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // By default we build a config with a simple map‑like property.
        // Individual tests that need a different configuration will rebuild {@code config}
        // inside the test method.
        config = new SmallRyeConfigBuilder().withSources(config("my.map", "a=1,b=2")).build();
    }

    /**
     * Helper that creates a {@link ConfigSource} from an even number of key/value strings.
     */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new SimpleConfigSource(map);
    }

    @Test
    void getValuesWithDefaultConverters() {
        // Obtain the built‑in converters for String (key) and Integer (value)
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> map = config.getValues("my.map", keyConverter, valueConverter);
        assertEquals(2, map.size());
        assertEquals(1, map.get("a"));
        assertEquals(2, map.get("b"));
    }

    @Test
    void getValuesWithCustomKeyConverter() {
        // Custom converter that upper‑cases the key strings
        Converter<String> upperCaseKeyConverter = new UpperCaseStringConverter();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> map = config.getValues("my.map", upperCaseKeyConverter, valueConverter);
        assertEquals(2, map.size());
        assertEquals(1, map.get("A"));
        assertEquals(2, map.get("B"));
        // Original lower‑case keys should not be present
        assertNull(map.get("a"));
        assertNull(map.get("b"));
    }

    @Test
    void getValuesWhenPropertyIsMissing() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        assertThrows(NoSuchElementException.class, () -> config.getValues("non.existing", keyConv, valConv));
    }

    @Test
    void getValuesWithIdentityConvertersAndMultipleEntries() {
        // Build a config with dotted entries under the same prefix.
        config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "10", "my.map.key2", "20")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> result = config.getValues("my.map", keyConv, valConv);
        assertEquals(2, result.size());
        assertEquals(10, result.get("key1"));
        assertEquals(20, result.get("key2"));
        // Verify that the concrete map implementation is a HashMap
        assertTrue(result.getClass().equals(HashMap.class));
    }

    @Test
    void getValuesReturnsEmptyMapWhenNoIndexedPropertiesExist() {
        // No property named "empty.map" is defined.
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Map<String, String> result = config.getValues("empty.map", keyConv, valConv);
        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertTrue(result.getClass().equals(HashMap.class));
    }

    @Test
    void getValuesRejectsNullName() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getValues(null, keyConv, valConv));
    }

    @Test
    void getValuesRejectsNullKeyConverter() {
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getValues("my.map", null, valConv));
    }

    @Test
    void getValuesRejectsNullValueConverter() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        // Cast null to the appropriate type to avoid overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getValues("my.map", keyConv, (Converter<String>) null));
    }

    @Test
    void getValuesRejectsEmptyName() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", keyConv, valConv));
    }

    @Test
    void getValuesRejectsWhitespaceOnlyName() {
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("   ", keyConv, valConv));
    }

    @Test
    void getValuesPropagatesValueConversionFailure() {
        // bad.map[0]=abc (non numeric)
        config = new SmallRyeConfigBuilder().withSources(config("bad.map", "x=abc")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        // will throw NumberFormatException
        Converter<Integer> failingValConv = Integer::valueOf;
        assertThrows(ConfigException.class, () -> config.getValues("bad.map", keyConv, failingValConv));
    }

    @Test
    void getValuesPropagatesKeyConversionFailure() {
        config = new SmallRyeConfigBuilder().withSources(config("bad.key.map", "foo=bar")).build();
        Converter<String> failingKeyConv = v -> {
            throw new IllegalArgumentException("forced key failure");
        };
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(ConfigException.class, () -> config.getValues("bad.key.map", failingKeyConv, valConv));
    }

    @Test
    void getValuesRejectsNullValueReturnedByConverter() {
        config = new SmallRyeConfigBuilder().withSources(config("null.value.map", "k=anything")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        // always returns null
        Converter<String> nullReturningValConv = v -> null;
        assertThrows(NullPointerException.class, () -> config.getValues("null.value.map", keyConv, nullReturningValConv));
    }

    @Test
    void getValuesIgnoresMissingIndexedEntries() {
        config = new SmallRyeConfigBuilder().withSources(config("gap.map[0]", "value0", "gap.map[2]", "value2")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Map<String, String> result = config.getValues("gap.map", keyConv, valConv);
        assertEquals(2, result.size());
        assertEquals("value0", result.get("0"));
        assertEquals("value2", result.get("2"));
        assertFalse(result.containsKey("1"));
    }

    @Test
    void getValuesUsesHigherPrioritySourceForDuplicateKeys() {
        // First source defines dup.map.key=42, second source (higher priority) defines dup.map.key=99
        config = new SmallRyeConfigBuilder().withSources(config("dup.map.key", "42"), config("dup.map.key", "99")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> result = config.getValues("dup.map", keyConv, valConv);
        assertEquals(1, result.size());
        assertEquals(99, result.get("key"));
    }

    @Test
    void getValuesMergesIndexedAndDottedRepresentations() {
        config = new SmallRyeConfigBuilder().withSources(config("mixed.map.a", "dotValue"), config("mixed.map[1]", "indexedValue")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Map<String, String> result = config.getValues("mixed.map", keyConv, valConv);
        assertEquals(2, result.size());
        assertEquals("dotValue", result.get("a"));
        assertEquals("indexedValue", result.get("1"));
    }

    @Test
    void getValuesReturnsDistinctMapInstancesOnRepeatedCalls() {
        config = new SmallRyeConfigBuilder().withSources(config("repeat.map.x", "1", "repeat.map.y", "2")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> first = config.getValues("repeat.map", keyConv, valConv);
        Map<String, Integer> second = config.getValues("repeat.map", keyConv, valConv);
        assertNotSame(first, second);
        assertEquals(first, second);
        // Mutating one map must not affect the other
        first.put("z", 3);
        assertFalse(second.containsKey("z"));
    }

    @Test
    void getValuesHandlesLargeNumberOfEntries() {
        // Build 1000 entries: big.map.k0=0 … big.map.k999=999
        Map<String, String> bigMapData = new HashMap<>();
        // anonymous subclass to satisfy the abstract class
        MapBackedConfigSource source = new MapBackedConfigSource("bigMap", bigMapData) {

            @Override
            public int getOrdinal() {
                return 100;
            }
        };
        IntStream.range(0, 1000).forEach(i -> bigMapData.put("big.map.k" + i, String.valueOf(i)));
        config = new SmallRyeConfigBuilder().withSources(source).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> result = config.getValues("big.map", keyConv, valConv);
        assertEquals(1000, result.size());
        assertEquals(0, result.get("k0"));
        assertEquals(999, result.get("k999"));
    }

    @Test
    void getValuesCorrectlyUnquotesSpecialKeys() {
        // Keys contain spaces, dots and special characters. SmallRyeConfig uses quoting with double quotes.
        config = new SmallRyeConfigBuilder().withSources(config("special.map.\"key with space\"", "value1"), config("special.map.key.with.dots", "value2"), config("special.map.\"key-with-@-!\"", "value3")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Map<String, String> result = config.getValues("special.map", keyConv, valConv);
        assertEquals(3, result.size());
        assertEquals("value1", result.get("key with space"));
        assertEquals("value2", result.get("key.with.dots"));
        assertEquals("value3", result.get("key-with-@-!"));
    }

    @Test
    void getValuesFailsWhenPrefixDenotesScalarProperty() {
        config = new SmallRyeConfigBuilder().withSources(config("scalar.prop", "plainValue")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(ConfigException.class, () -> config.getValues("scalar.prop", keyConv, valConv));
    }

    @Test
    void getValuesFailsOnNonNumericIndexedKey() {
        config = new SmallRyeConfigBuilder().withSources(config("bad.index.map[abc]", "value")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(ConfigException.class, () -> config.getValues("bad.index.map", keyConv, valConv));
    }
}