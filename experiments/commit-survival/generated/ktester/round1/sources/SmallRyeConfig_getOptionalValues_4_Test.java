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
import java.util.Set;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_4_Test {

    /**
     * Simple {@link Converter} that always returns {@code null}.
     */
    private static class NullReturningConverter<T> implements Converter<T> {

        @Override
        public T convert(String value) {
            return null;
        }
    }

    /**
     * {@link Converter} that throws the supplied unchecked exception for any input.
     */
    private static class ThrowingConverter<T> implements Converter<T> {

        private final RuntimeException ex;

        ThrowingConverter(RuntimeException ex) {
            this.ex = ex;
        }

        @Override
        public T convert(String value) {
            throw ex;
        }
    }

    /**
     * Builds a {@link SmallRyeConfig} containing the supplied key/value pairs.
     */
    private SmallRyeConfig configOf(String... kv) {
        return new SmallRyeConfigBuilder().withSources(config(kv)).build();
    }

    /**
     * Helper that creates a {@link ConfigSource} from an alternating list of keys and values.
     */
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
     * When a map‑style property is present, the method must return an {@link Optional}
     * containing a map with converted keys and values.
     */
    @Test
    void getOptionalValues_mapPresent() {
        // given: a configuration source with indexed map entries
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "one", "my.map.2", "two", "my.map.3", "three")).build();
        // when: we request the optional map using converters for Integer keys and String values
        Converter<Integer> keyConverter = config.getConverter(Integer.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        Optional<Map<Integer, String>> result = config.getOptionalValues("my.map", keyConverter, valueConverter);
        // then: the optional is present and contains the expected map entries
        assertTrue(result.isPresent(), "Optional should be present when the map exists");
        Map<Integer, String> map = result.get();
        assertEquals(3, map.size(), "Map should contain three entries");
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
        assertEquals("three", map.get(3));
    }

    /**
     * When the requested map property does not exist, the method must return an empty {@link Optional}.
     */
    @Test
    void getOptionalValues_mapAbsent() {
        // given: an empty configuration (no sources)
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // when: we request a map that is not defined
        Converter<Integer> keyConverter = config.getConverter(Integer.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        Optional<Map<Integer, String>> result = config.getOptionalValues("non.existent.map", keyConverter, valueConverter);
        // then: the optional should be empty
        assertFalse(result.isPresent(), "Optional should be empty when the map does not exist");
    }

    /**
     * Happy‑path: property exists with a well‑formed comma‑separated list of key=value pairs.
     */
    @Test
    void getOptionalValues_happyPath_booleanValues() {
        SmallRyeConfig config = configOf("my.map", "1=true,2=false");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        Optional<Map<Integer, Boolean>> opt = config.getOptionalValues("my.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        Map<Integer, Boolean> map = opt.get();
        assertEquals(2, map.size());
        assertTrue(map.get(1));
        assertFalse(map.get(2));
    }

    /**
     * Property exists but its raw value is an empty string – should yield an empty map.
     */
    @Test
    void getOptionalValues_emptyRawValue_returnsEmptyMap() {
        SmallRyeConfig config = configOf("empty.map", "");
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Optional<Map<String, String>> opt = config.getOptionalValues("empty.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        assertTrue(opt.get().isEmpty(), "Map should be empty when raw value is empty");
    }

    /**
     * Null property name must cause NPE before any processing.
     */
    @Test
    void getOptionalValues_nullPropertyName_throwsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, keyConv, valConv));
    }

    /**
     * Null key converter must cause NPE.
     */
    @Test
    void getOptionalValues_nullKeyConverter_throwsNPE() {
        SmallRyeConfig config = configOf("my.map", "1=true");
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", null, valConv));
    }

    /**
     * Null value converter must cause NPE.
     */
    @Test
    void getOptionalValues_nullValueConverter_throwsNPE() {
        SmallRyeConfig config = configOf("my.map", "1=true");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        // Cast null to Converter to avoid overload ambiguity
        assertThrows(NullPointerException.class, () -> config.getOptionalValues("my.map", keyConv, (Converter<?>) null));
    }

    /**
     * Malformed entry (missing '=') must raise a configuration exception.
     */
    @Test
    void getOptionalValues_malformedEntry_throwsException() {
        SmallRyeConfig config = configOf("bad.map", "1=true,invalidEntry");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("bad.map", keyConv, valConv));
    }

    /**
     * Key conversion failure (non‑numeric key) must propagate as a configuration exception.
     */
    @Test
    void getOptionalValues_keyConversionFailure_throwsException() {
        SmallRyeConfig config = configOf("bad.key.map", "notAnInt=true");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("bad.key.map", keyConv, valConv));
    }

    /**
     * Value conversion failure (non‑boolean value) must propagate as a configuration exception.
     */
    @Test
    void getOptionalValues_valueConversionFailure_throwsException() {
        SmallRyeConfig config = configOf("bad.value.map", "1=notABool");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("bad.value.map", keyConv, valConv));
    }

    /**
     * Duplicate keys – later entry overwrites earlier one.
     */
    @Test
    void getOptionalValues_duplicateKeys_lastOneWins() {
        SmallRyeConfig config = configOf("duplicate.map", "1=true,1=false");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        Optional<Map<Integer, Boolean>> opt = config.getOptionalValues("duplicate.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        Map<Integer, Boolean> map = opt.get();
        assertEquals(1, map.size());
        assertFalse(map.get(1), "The second occurrence (false) should overwrite the first");
    }

    /**
     * Whitespace around keys, values and separators must be ignored.
     */
    @Test
    void getOptionalValues_whitespaceTolerance() {
        SmallRyeConfig config = configOf("whitespace.map", " 1 = true , 2 = false ");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        Optional<Map<Integer, Boolean>> opt = config.getOptionalValues("whitespace.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        Map<Integer, Boolean> map = opt.get();
        assertEquals(2, map.size());
        assertTrue(map.get(1));
        assertFalse(map.get(2));
    }

    /**
     * Empty entries between commas must be ignored.
     */
    @Test
    void getOptionalValues_emptyEntriesAreIgnored() {
        SmallRyeConfig config = configOf("empty.entries.map", "1=true,,2=false,");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<Boolean> valConv = config.getConverter(Boolean.class).orElseThrow();
        Optional<Map<Integer, Boolean>> opt = config.getOptionalValues("empty.entries.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        Map<Integer, Boolean> map = opt.get();
        assertEquals(2, map.size());
        assertTrue(map.get(1));
        assertFalse(map.get(2));
    }

    /**
     * Empty key (\"=value\") must raise a configuration exception.
     */
    @Test
    void getOptionalValues_emptyKey_throwsException() {
        SmallRyeConfig config = configOf("empty.key.map", "=true,2=false");
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("empty.key.map", keyConv, valConv));
    }

    /**
     * Empty value is allowed – should be converted to an empty string.
     */
    @Test
    void getOptionalValues_emptyValue_isAccepted() {
        SmallRyeConfig config = configOf("empty.value.map", "1=,2=foo");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        Optional<Map<Integer, String>> opt = config.getOptionalValues("empty.value.map", keyConv, valConv);
        assertTrue(opt.isPresent());
        Map<Integer, String> map = opt.get();
        assertEquals(2, map.size());
        assertEquals("", map.get(1), "Empty string should be stored as the value for key 1");
        assertEquals("foo", map.get(2));
    }

    /**
     * Empty property name must be rejected with IllegalArgumentException.
     */
    @Test
    void getOptionalValues_emptyPropertyName_throwsIllegalArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", keyConv, valConv));
    }

    /**
     * Blank (whitespace‑only) property name must be rejected with IllegalArgumentException.
     */
    @Test
    void getOptionalValues_blankPropertyName_throwsIllegalArgument() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = config.getConverter(String.class).orElseThrow();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("   ", keyConv, valConv));
    }

    /**
     * Converter that returns {@code null} for keys – should result in NPE (or ConfigException).
     */
    @Test
    void getOptionalValues_keyConverterReturnsNull_throwsException() {
        SmallRyeConfig config = configOf("null.key.map", "1=foo");
        Converter<Integer> nullKeyConv = new NullReturningConverter<>();
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("null.key.map", nullKeyConv, valConv));
    }

    /**
     * Converter that returns {@code null} for values – should result in NPE (or ConfigException).
     */
    @Test
    void getOptionalValues_valueConverterReturnsNull_throwsException() {
        SmallRyeConfig config = configOf("null.value.map", "1=foo");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<String> nullValConv = new NullReturningConverter<>();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("null.value.map", keyConv, nullValConv));
    }

    /**
     * Key converter that throws NumberFormatException – must be wrapped/propagated as a configuration exception.
     */
    @Test
    void getOptionalValues_keyConverterThrowsUnchecked_throwsException() {
        SmallRyeConfig config = configOf("exception.key.map", "1=foo");
        Converter<Integer> throwingKeyConv = new ThrowingConverter<>(new NumberFormatException("boom"));
        Converter<String> valConv = config.getConverter(String.class).orElseThrow();
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("exception.key.map", throwingKeyConv, valConv));
    }

    /**
     * Value converter that throws IllegalArgumentException – must be wrapped/propagated as a configuration exception.
     */
    @Test
    void getOptionalValues_valueConverterThrowsUnchecked_throwsException() {
        SmallRyeConfig config = configOf("exception.value.map", "1=foo");
        Converter<Integer> keyConv = config.getConverter(Integer.class).orElseThrow();
        Converter<String> throwingValConv = new ThrowingConverter<>(new IllegalArgumentException("bad value"));
        assertThrows(RuntimeException.class, () -> config.getOptionalValues("exception.value.map", keyConv, throwingValConv));
    }
}
