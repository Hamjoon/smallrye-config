package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Collections;
import java.util.HashMap;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.Set;
// import org.eclipse.microprofile.config.ConfigException;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_4_Test {

    /* ---------------------------------------------------------------------- */
    private static ConfigSource config(String... kv) {
        if (kv.length % 2 != 0) {
            throw new IllegalArgumentException("Even number of arguments required (key/value pairs)");
        }
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            map.put(kv[i], kv[i + 1]);
        }
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.unmodifiableMap(map);
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String key) {
                return map.get(key);
            }

            @Override
            public String getName() {
                return "test-config-source";
            }

            @Override
            public Set<String> getPropertyNames() {
                return Collections.unmodifiableSet(map.keySet());
            }
        };
    }

    /**
     * Verify that a map property defined via individual keys is correctly returned
     * when using explicit key/value converters.
     */
    @Test
    void getOptionalValuesWithConverters_present() {
        // given – a configuration source containing a map‑like structure
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "10", "my.map.key2", "20")).build();
        // when – the optional map is retrieved using converters for Integer keys and values
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Optional<Map<Integer, Integer>> result = config.getOptionalValues("my.map", intConverter, intConverter);
        // then – the map is present and contains the expected entries
        assertTrue(result.isPresent(), "Optional map should be present");
        Map<Integer, Integer> map = result.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals(Integer.valueOf(10), map.get(10), "Key 10 should map to value 10");
        assertEquals(Integer.valueOf(20), map.get(20), "Key 20 should map to value 20");
    }

    /**
     * Verify that an absent map property yields an empty {@link Optional}.
     */
    @Test
    void getOptionalValuesWithConverters_absent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> intConverter = config.getConverter(Integer.class).orElseThrow();
        Optional<Map<Integer, Integer>> result = config.getOptionalValues("non.existent.map", intConverter, intConverter);
        assertTrue(result.isEmpty(), "Optional map should be empty for a missing property");
    }

    /**
     * Invalid arguments – null checks **
     */
    @Test
    void getOptionalValues_nullName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s.trim();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, conv, conv), "Method must throw NPE when property name is null");
    }

    @Test
    void getOptionalValues_nullKeyConverter_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s.trim();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", (Converter<String>) null, conv), "Method must throw NPE when key converter is null");
    }

    @Test
    void getOptionalValues_nullValueConverter_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s.trim();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", conv, (Converter<String>) null), "Method must throw NPE when value converter is null");
    }

    /**
     * Property not present – empty Optional **
     */
    @Test
    void getOptionalValues_propertyNotPresent_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("non.existent.map", conv, conv);
        assertTrue(result.isEmpty(), "Expected empty Optional for missing property");
    }

    /**
     * Empty property value – empty map wrapped in Optional **
     */
    @Test
    void getOptionalValues_emptyPropertyValue_returnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.map", "")).build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("empty.map", conv, conv);
        assertTrue(result.isPresent(), "Optional should be present even for empty value");
        assertTrue(result.get().isEmpty(), "Returned map must be empty");
    }

    /**
     * Successful conversion – simple string map **
     */
    @Test
    void getOptionalValues_successfulStringMapConversion() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("simple.map", "1=true,2=false")).build();
        Converter<Integer> keyConv = s -> Integer.valueOf(s.trim());
        Converter<Boolean> valConv = s -> Boolean.valueOf(s.trim());
        Optional<Map<Integer, Boolean>> result = config.getOptionalValues("simple.map", keyConv, valConv);
        assertTrue(result.isPresent());
        Map<Integer, Boolean> expected = new HashMap<>();
        expected.put(1, true);
        expected.put(2, false);
        assertEquals(expected, result.get());
    }

    /**
     * Conversion failure – invalid value format **
     */
    @Test
    void getOptionalValues_invalidValueFormat_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.map", "1=notABoolean")).build();
        Converter<Integer> keyConv = s -> Integer.valueOf(s.trim());
        Converter<Boolean> valConv = s -> Boolean.valueOf(s.trim());
        // ConfigException extends RuntimeException
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("bad.map", keyConv, valConv), "Conversion of an invalid boolean should raise an exception");
    }

    /**
     * Duplicate keys – last entry wins **
     */
    @Test
    void getOptionalValues_duplicateKeys_lastWins() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.map", "key=first,key=second")).build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("dup.map", conv, conv);
        assertTrue(result.isPresent());
        Map<String, String> map = result.get();
        assertEquals(1, map.size());
        assertEquals("second", map.get("key"));
    }

    /**
     * Whitespace handling – trimming **
     */
    @Test
    void getOptionalValues_whitespaceTrimming() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("whitespace.map", " a = true , b = false ")).build();
        Converter<String> keyConv = s -> s.trim();
        Converter<Boolean> valConv = s -> Boolean.valueOf(s.trim());
        Optional<Map<String, Boolean>> result = config.getOptionalValues("whitespace.map", keyConv, valConv);
        assertTrue(result.isPresent());
        Map<String, Boolean> expected = new HashMap<>();
        expected.put("a", true);
        expected.put("b", false);
        assertEquals(expected, result.get());
    }

    /**
     * Trailing delimiter – ignored empty entry **
     */
    @Test
    void getOptionalValues_trailingDelimiter_ignoresEmpty() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("trailing.delim.map", "key1=val1,key2=val2,")).build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("trailing.delim.map", conv, conv);
        assertTrue(result.isPresent());
        Map<String, String> expected = new HashMap<>();
        expected.put("key1", "val1");
        expected.put("key2", "val2");
        assertEquals(expected, result.get());
    }

    /**
     * Key conversion failure – exception propagation **
     */
    @Test
    void getOptionalValues_keyConversionFailure_propagatesException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.key.map", "notAnInt=val")).build();
        Converter<Integer> keyConv = s -> Integer.valueOf(s.trim());
        Converter<String> valConv = s -> s.trim();
        assertThrows(NumberFormatException.class, () -> config.getOptionalValues("bad.key.map", keyConv, valConv), "Key conversion failure must propagate NumberFormatException");
    }

    /**
     * Value conversion returns null – map contains null value **
     */
    @Test
    void getOptionalValues_valueConverterReturnsNull() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.value.map", "k1=val,k2=null")).build();
        Converter<String> keyConv = s -> s.trim();
        Converter<String> valConv = s -> "null".equals(s) ? null : s;
        Optional<Map<String, String>> result = config.getOptionalValues("null.value.map", keyConv, valConv);
        assertTrue(result.isPresent());
        Map<String, String> map = result.get();
        assertEquals(2, map.size());
        assertEquals("val", map.get("k1"));
        assertNull(map.get("k2"), "Value 'null' should be converted to a null entry");
    }

    /**
     * Empty property name – empty Optional **
     */
    @Test
    void getOptionalValues_emptyPropertyName_returnsEmptyOptional() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("", conv, conv);
        assertTrue(result.isEmpty(), "Empty property name should yield empty Optional");
    }

    /**
     * Property with only delimiters – empty map **
     */
    @Test
    void getOptionalValues_onlyDelimiters_returnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("only.delims.map", ",,,")).build();
        Converter<String> conv = s -> s.trim();
        Optional<Map<String, String>> result = config.getOptionalValues("only.delims.map", conv, conv);
        assertTrue(result.isPresent());
        assertTrue(result.get().isEmpty(), "Only delimiters should produce an empty map");
    }

    /**
     * Malformed entry – missing equals delimiter **
     */
    @Test
    void getOptionalValues_malformedEntry_missingEquals_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("malformed.map", "key1value1,key2=value2")).build();
        Converter<String> conv = s -> s.trim();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("malformed.map", conv, conv), "Missing '=' should cause ConfigException");
    }

    /**
     * Empty key – missing key before delimiter **
     */
    @Test
    void getOptionalValues_emptyKey_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.key.map", "=someValue,key2=val2")).build();
        Converter<String> conv = s -> s.trim();
        assertThrows(ConfigException.class, () -> config.getOptionalValues("empty.key.map", conv, conv), "Empty key should cause ConfigException");
    }

    /**
     * Empty value with strict converter – conversion exception **
     */
    @Test
    void getOptionalValues_emptyValue_strictConverter_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.value.map", "key1=")).build();
        Converter<String> keyConv = s -> s.trim();
        Converter<String> valConv = s -> {
            if (s.isEmpty()) {
                throw new IllegalArgumentException("empty");
            }
            return s;
        };
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("empty.value.map", keyConv, valConv), "Empty value with strict converter must propagate IllegalArgumentException");
    }

    /**
     * Key converter returns null – NullPointerException **
     */
    @Test
    void getOptionalValues_keyConverterReturnsNull_throwsException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.key.map", "k1=v1")).build();
        // deliberately returns null
        Converter<String> keyConv = s -> null;
        Converter<String> valConv = s -> s.trim();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.key.map", keyConv, valConv), "Null key from converter should cause NullPointerException");
    }
}