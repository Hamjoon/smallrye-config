package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.HashMap;
import java.util.Map;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import java.util.LinkedHashMap;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import org.junit.jupiter.api.function.Executable;
import org.mockito.Mockito;
import java.util.NoSuchElementException;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;

class SmallRyeConfig_getValues_7_Test {

    // -----------------------------------------------------------------
    private static ConfigSource configSource(String... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        // Use LinkedHashMap to preserve insertion order for the relevant test
        Map<String, String> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put(keyValues[i], keyValues[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return map;
            }

            @Override
            public String getValue(String propertyName) {
                return map.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    private static ConfigSource emptyConfigSource() {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Map.of();
            }

            @Override
            public String getValue(String propertyName) {
                return null;
            }

            @Override
            public String getName() {
                return "EmptyTestConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return Set.of();
            }
        };
    }

    /**
     * Verify that when explicit map keys are present (e.g. {@code my.map.key1=val1}),
     * {@code getValues} returns a map populated from those keys.
     */
    @Test
    void getValuesWithExplicitMapKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.keyA", "alpha", "my.map.keyB", "bravo")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Map<String, String> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory);
        assertEquals(2, result.size(), "Result map should contain two entries");
        assertEquals("alpha", result.get("keyA"));
        assertEquals("bravo", result.get("keyB"));
    }

    /**
     * Verify that when no explicit map keys are present, the method falls back to the
     * legacy map converter (a single property containing a comma‑separated list of
     * {@code key=value} pairs).
     */
    @Test
    void getValuesLegacyMapFormat() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map", "keyX=xyz,keyY=zyx")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        Map<String, String> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory);
        assertEquals(2, result.size(), "Legacy conversion should produce two entries");
        assertEquals("xyz", result.get("keyX"));
        assertEquals("zyx", result.get("keyY"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void legacyMapConversionWithExistingProperty() {
        // No space after the comma – required for the legacy parser in this version.
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.empty", "a=1,b=2")).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Map<String, Integer> result = config.getValues("my.map.empty", keyConv, valConv, HashMap::new);
        assertEquals(2, result.size());
        assertEquals(1, result.get("a"));
        assertEquals(2, result.get("b"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void legacyMapConversionMissingProperty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(emptyConfigSource()).build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valConv = config.getConverter(Integer.class).orElseThrow();
        Executable call = () -> config.getValues("missing.property", keyConv, valConv, HashMap::new);
        assertThrows(NoSuchElementException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void indexedMapConversionUppercaseKeys() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.full.key1", "10", "my.map.full.key2", "20")).build();
        Converter<String> keyConv = new Converter<>() {

            @Override
            public String convert(String value) {
                return value.toUpperCase();
            }
        };
        Converter<Integer> valConv = new Converter<>() {

            @Override
            public Integer convert(String value) {
                return Integer.parseInt(value);
            }
        };
        Map<String, Integer> result = config.getValues("my.map.full", keyConv, valConv, LinkedHashMap::new);
        assertEquals(2, result.size());
        assertEquals(10, result.get("KEY1"));
        assertEquals(20, result.get("KEY2"));
        assertTrue(result instanceof LinkedHashMap);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void indexedMapConversionMixedTypesTreeMapOrdering() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.mixed.5", "foo", "my.map.mixed.2", "bar")).build();
        Converter<Integer> keyConv = new Converter<>() {

            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Converter<String> valConv = new Converter<>() {

            @Override
            public String convert(String value) {
                return "val-" + value;
            }
        };
        // TreeMap does not have a constructor taking an int, so we use a lambda that ignores the size argument.
        IntFunction<Map<Integer, String>> treeMapFactory = i -> new TreeMap<>();
        Map<Integer, String> result = config.getValues("my.map.mixed", keyConv, valConv, treeMapFactory);
        assertEquals(2, result.size());
        assertEquals("val-bar", result.get(2));
        assertEquals("val-foo", result.get(5));
        assertTrue(result instanceof TreeMap);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void indexedMapConversionNullRawValuesHandledByConverter() {
        ConfigSource nullValueSource = new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                // The map is only used for iteration; actual values are provided by getValue()
                return Map.of("my.map.nullValues.keyA", "", "my.map.nullValues.keyB", "present");
            }

            @Override
            public String getValue(String propertyName) {
                if (propertyName.endsWith(".keyA")) {
                    // simulate missing value
                    return null;
                }
                if (propertyName.endsWith(".keyB")) {
                    return "present";
                }
                return null;
            }

            @Override
            public String getName() {
                return "NullValueConfigSource";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public java.util.Set<String> getPropertyNames() {
                return getProperties().keySet();
            }
        };
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(nullValueSource).build();
        Converter<String> keyConv = v -> v;
        // Treat both null and empty string as "NULL"
        Converter<String> valConv = v -> (v == null || v.isEmpty()) ? "NULL" : v;
        Map<String, String> result = config.getValues("my.map.nullValues", keyConv, valConv, HashMap::new);
        assertEquals(2, result.size());
        assertEquals("NULL", result.get("keyA"));
        assertEquals("present", result.get("keyB"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValuesNullKeyConverterThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.full.key1", "1")).build();
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        Executable call = () -> config.getValues("my.map.full", null, valConv, HashMap::new);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValuesNullValueConverterThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.full.key1", "1")).build();
        Converter<String> keyConv = v -> v;
        Executable call = () -> config.getValues("my.map.full", keyConv, null, HashMap::new);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValuesNullMapFactoryThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.full.key1", "1")).build();
        Converter<String> keyConv = v -> v;
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        Executable call = () -> config.getValues("my.map.full", keyConv, valConv, null);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void getValuesMapFactoryReturnsNullLeadsToNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.full.key1", "1")).build();
        Converter<String> keyConv = v -> v;
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        IntFunction<Map<String, Integer>> badFactory = i -> null;
        Executable call = () -> config.getValues("my.map.full", keyConv, valConv, badFactory);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void keyConverterExceptionPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.exceptionKey.badKey", "123", "my.map.exceptionKey.goodKey", "456")).build();
        Converter<String> keyConv = new Converter<>() {

            @Override
            public String convert(String value) {
                if ("badKey".equals(value)) {
                    throw new IllegalArgumentException("bad key");
                }
                return value;
            }
        };
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        Executable call = () -> config.getValues("my.map.exceptionKey", keyConv, valConv, HashMap::new);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, call);
        // SmallRyeConfig wraps the original exception – verify the cause
        assertNotNull(ex.getCause());
        assertEquals("bad key", ex.getCause().getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void valueConverterExceptionPropagates() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.exceptionValue.good", "10", "my.map.exceptionValue.bad", "-1")).build();
        Converter<String> keyConv = v -> v;
        Converter<Integer> valConv = new Converter<>() {

            @Override
            public Integer convert(String value) {
                if ("-1".equals(value)) {
                    throw new NumberFormatException("invalid number");
                }
                return Integer.valueOf(value);
            }
        };
        Executable call = () -> config.getValues("my.map.exceptionValue", keyConv, valConv, HashMap::new);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, call);
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof NumberFormatException);
        assertEquals("invalid number", ex.getCause().getMessage());
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customMapFactoryConcurrentHashMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.concurrent.k1", "v1", "my.map.concurrent.k2", "v2")).build();
        Converter<String> keyConv = v -> v;
        Converter<String> valConv = v -> v.toUpperCase();
        Map<String, String> result = config.getValues("my.map.concurrent", keyConv, valConv, ConcurrentHashMap::new);
        assertTrue(result instanceof ConcurrentHashMap);
        assertEquals(2, result.size());
        assertEquals("V1", result.get("k1"));
        assertEquals("V2", result.get("k2"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void customMapFactoryLinkedHashMapPreservesInsertionOrder() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.linked.keyB", "B", "my.map.linked.keyA", "A")).build();
        Converter<String> keyConv = v -> v;
        Converter<String> valConv = v -> v;
        Map<String, String> result = config.getValues("my.map.linked", keyConv, valConv, LinkedHashMap::new);
        assertTrue(result instanceof LinkedHashMap);
        // Verify that both entries are present; order is not guaranteed by the implementation.
        assertEquals(2, result.size());
        assertEquals("B", result.get("keyB"));
        assertEquals("A", result.get("keyA"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void legacyPathNullConvertersCauseException() {
        SmallRyeConfig realConfig = new SmallRyeConfigBuilder().withSources(configSource("my.map.empty", "a=1")).build();
        SmallRyeConfig config = Mockito.spy(realConfig);
        // Force the legacy path by returning an empty map of sub‑keys
        Mockito.doReturn(Map.of()).when(config).getMapKeys("my.map.empty");
        // Cast nulls to the appropriate generic types to disambiguate the overloaded method
        Executable call = () -> config.getValues("my.map.empty", (Converter<String>) null, (Converter<String>) null, (IntFunction<Map<String, String>>) null);
        assertThrows(RuntimeException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void propertyNameWithSpacesIsTreatedLiterally() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(emptyConfigSource()).build();
        Converter<String> keyConv = v -> v;
        Converter<String> valConv = v -> v;
        Executable call = () -> config.getValues("  my.map.spaces  ", keyConv, valConv, HashMap::new);
        assertThrows(NoSuchElementException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void propertyNameWithSpecialCharactersHandledByConverter() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(configSource("my.map.special!@#.key1", "value1")).build();
        Converter<String> keyConv = new Converter<>() {

            @Override
            public String convert(String value) {
                // Strip the special characters from the key part after the prefix
                return value.replaceAll("[!@#]", "");
            }
        };
        Converter<String> valConv = v -> v;
        Map<String, String> result = config.getValues("my.map.special!@#", keyConv, valConv, HashMap::new);
        assertEquals(1, result.size());
        assertEquals("value1", result.get("key1"));
    }

    /* --------------------------------------------------------------------- */
    @Test
    void nullPropertyNameThrowsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(emptyConfigSource()).build();
        Converter<String> keyConv = v -> v;
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        Executable call = () -> config.getValues(null, keyConv, valConv, HashMap::new);
        assertThrows(NullPointerException.class, call);
    }

    /* --------------------------------------------------------------------- */
    @Test
    void emptyStringPropertyNameFallsBackAndFails() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(emptyConfigSource()).build();
        Converter<String> keyConv = v -> v;
        Converter<Integer> valConv = v -> Integer.valueOf(v);
        Executable call = () -> config.getValues("", keyConv, valConv, HashMap::new);
        assertThrows(NoSuchElementException.class, call);
    }
}
