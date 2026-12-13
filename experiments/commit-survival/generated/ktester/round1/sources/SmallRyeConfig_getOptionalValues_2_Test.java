package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.*;
import java.util.function.IntFunction;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import static org.mockito.Mockito.*;
import org.eclipse.microprofile.config.spi.ConfigSource;

class SmallRyeConfig_getOptionalValues_2_Test {

    @Nested
    @DisplayName("Successful retrieval – indexed map entries")
    class IndexedMapSuccess {

        @Test
        @DisplayName("Map with explicit indexed key/value entries")
        void mapWithIndexEntries() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map[0].key", "a", "my.map[0].value", "1", "my.map[1].key", "b", "my.map[1].value", "2")).build();
            Optional<Map<String, Integer>> opt = config.getOptionalValues("my.map", String.class, Integer.class);
            assertTrue(opt.isPresent());
            assertEquals(Map.of("a", 1, "b", 2), opt.get());
        }

        @Test
        @DisplayName("Empty map representation should be treated as absent")
        void emptyMapRepresentation() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.entries", "")).build();
            Optional<Map<String, String>> opt = config.getOptionalValues("empty.entries", String.class, String.class);
            assertFalse(opt.isPresent(), "Empty string value does not represent a map");
        }

        @Test
        @DisplayName("Duplicate keys – last occurrence wins")
        void duplicateKeys() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.map[0].key", "key", "dup.map[0].value", "first", "dup.map[1].key", "key", "dup.map[1].value", "second")).build();
            Optional<Map<String, String>> opt = config.getOptionalValues("dup.map", String.class, String.class);
            assertTrue(opt.isPresent());
            assertEquals(Map.of("key", "second"), opt.get());
        }

        @Test
        @DisplayName("Non‑consecutive indexes are handled correctly")
        void nonConsecutiveIndexes() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("gap.map[0].key", "first", "gap.map[0].value", "1", "gap.map[2].key", "second", "gap.map[2].value", "2")).build();
            Optional<Map<String, Integer>> opt = config.getOptionalValues("gap.map", String.class, Integer.class);
            assertTrue(opt.isPresent());
            assertEquals(Map.of("first", 1, "second", 2), opt.get());
        }

        @Test
        @DisplayName("Missing key or value results in an empty map")
        void missingKeyOrValue() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(// no value for index 0
            // no value for index 0
            "partial.map[0].key", "onlyKey", "partial.map[1].value", "5")).build();
            Optional<Map<String, Integer>> opt = config.getOptionalValues("partial.map", String.class, Integer.class);
            assertFalse(opt.isPresent(), "Incomplete entries should lead to Optional.empty()");
        }

        @Test
        @DisplayName("Whitespace‑only property name is rejected")
        void whitespaceOnlyPropertyName() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("   ", String.class, Integer.class));
        }

        @Test
        @DisplayName("Empty property name is rejected")
        void emptyPropertyName() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, Integer.class));
        }

        @Test
        @DisplayName("Quoted and trimmed values")
        void quotedAndTrimmedValues() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.map[0].key", "\"  spaced key  \"", "quoted.map[0].value", "'  spaced value  '")).build();
            Optional<Map<String, String>> opt = config.getOptionalValues("quoted.map", String.class, String.class);
            assertTrue(opt.isPresent());
            assertEquals(Map.of("spaced key", "spaced value"), opt.get());
        }

        @Test
        @DisplayName("Special characters are preserved")
        void specialCharactersPreserved() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("special.map[0].key", "key.with.dots", "special.map[0].value", "value-with-dash", "special.map[1].key", "key@unicode", "special.map[1].value", "välüe")).build();
            Optional<Map<String, String>> opt = config.getOptionalValues("special.map", String.class, String.class);
            assertTrue(opt.isPresent());
            Map<String, String> expected = Map.of("key.with.dots", "value-with-dash", "key@unicode", "välüe");
            assertEquals(expected, opt.get());
        }
    }

    @Nested
    @DisplayName("Converter‑related error handling")
    class ConverterErrorHandling {

        @Test
        @DisplayName("No converter for key type (LocalDate) → IllegalArgumentException")
        void missingKeyConverter() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("any.prop", LocalDate.class, String.class));
        }

        @Test
        @DisplayName("No converter for value type (LocalDate) → IllegalArgumentException")
        void missingValueConverter() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("any.prop", String.class, LocalDate.class));
        }

        @Test
        @DisplayName("Primitive key type (int) → IllegalArgumentException")
        void primitiveKeyType() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", int.class, String.class));
        }

        @Test
        @DisplayName("Primitive value type (boolean) → IllegalArgumentException")
        void primitiveValueType() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", String.class, boolean.class));
        }
    }

    @Nested
    @DisplayName("Null‑argument validation")
    class NullArgumentValidation {

        @Test
        @DisplayName("Null property name")
        void nullName() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, Integer.class));
        }

        @Test
        @DisplayName("Null keyClass")
        void nullKeyClass() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.prop", null, Integer.class));
        }

        @Test
        @DisplayName("Null valueClass")
        void nullValueClass() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            // Cast null to Class<String> to disambiguate the overload
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.prop", String.class, (Class<String>) null));
        }
    }

    @Nested
    @DisplayName("Conversion failure handling")
    class ConversionFailure {

        @Test
        @DisplayName("Key conversion failure (String → Integer)")
        void badKeyConversion() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.key.map[0].key", "abc", "bad.key.map[0].value", "val")).build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.key.map", Integer.class, String.class));
        }

        @Test
        @DisplayName("Value conversion failure (String → Integer)")
        void badValueConversion() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.value.map[0].key", "key", "bad.value.map[0].value", "notInt")).build();
            assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.value.map", String.class, Integer.class));
        }
    }

    @Nested
    @DisplayName("Large map boundary")
    class LargeMapBoundary {

        @Test
        @DisplayName("Map with 100 indexed entries")
        void hundredEntries() {
            // Build 100 entries: key = "k{i}", value = i
            List<String> entries = new ArrayList<>();
            for (int i = 0; i < 100; i++) {
                entries.add("big.map[" + i + "].key");
                entries.add("k" + i);
                entries.add("big.map[" + i + "].value");
                entries.add(String.valueOf(i));
            }
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(entries.toArray(new String[0]))).build();
            Optional<Map<String, Integer>> opt = config.getOptionalValues("big.map", String.class, Integer.class);
            assertTrue(opt.isPresent());
            Map<String, Integer> expected = IntStream.range(0, 100).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
            assertEquals(expected, opt.get());
        }
    }

    @Nested
    @DisplayName("Null conversion result handling (custom converters)")
    class NullConversionResult {

        @SuppressWarnings("unchecked")
        private static Converter<String> nullReturningKeyConverter() {
            Converter<String> converter = mock(Converter.class);
            // Return null only for the specific key "badKey"
            when(converter.convert("badKey")).thenReturn(null);
            // Normal conversion for any other value (identity)
            when(converter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            return converter;
        }

        @SuppressWarnings("unchecked")
        private static Converter<String> nullReturningValueConverter() {
            Converter<String> converter = mock(Converter.class);
            // Return null only for the specific value "badValue"
            when(converter.convert("badValue")).thenReturn(null);
            // Normal conversion for any other value (identity)
            when(converter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
            return converter;
        }

        @Test
        @DisplayName("Null key after conversion → NullPointerException")
        void nullKeyAfterConversion() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.key.map[0].key", "badKey", "null.key.map[0].value", "1")).withConverter(String.class, 0, nullReturningKeyConverter()).build();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.key.map", String.class, Integer.class));
        }

        @Test
        @DisplayName("Null value after conversion → NullPointerException")
        void nullValueAfterConversion() {
            SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.value.map[0].key", "key1", "null.value.map[0].value", "badValue")).withConverter(String.class, 0, nullReturningValueConverter()).build();
            assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.value.map", String.class, String.class));
        }
    }

    /* ---------------------------------------------------------------------- */
    private static ConfigSource config(String... entries) {
        Map<String, String> map = new HashMap<>();
        for (int i = 0; i < entries.length; i += 2) {
            map.put(entries[i], entries[i + 1]);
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
                return "test-config-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public Set<String> getPropertyNames() {
                return map.keySet();
            }
        };
    }

    /**
     * When the map property exists, the method should return an {@link Optional}
     * containing a map with the correctly converted keys and values.
     */
    @Test
    void getOptionalValues_mapPresent() {
        // "my.map.1" = "one", "my.map.2" = "two"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "one", "my.map.2", "two")).build();
        Optional<Map<Integer, String>> opt = config.getOptionalValues("my.map", Integer.class, String.class);
        assertTrue(opt.isPresent(), "Optional should be present when the map property exists");
        Map<Integer, String> map = opt.get();
        assertEquals(2, map.size(), "Map should contain two entries");
        assertEquals("one", map.get(1));
        assertEquals("two", map.get(2));
    }

    /**
     * When the map property does not exist, the method should return an empty
     * {@link Optional}.
     */
    @Test
    void getOptionalValues_mapAbsent() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Optional<Map<Integer, String>> opt = config.getOptionalValues("non.existent.map", Integer.class, String.class);
        assertFalse(opt.isPresent(), "Optional should be empty when the map property does not exist");
    }

    /**
     * Verify that the conversion works for non‑String key/value types.
     * Here we use {@code Long} keys and {@code Integer} values.
     */
    @Test
    void getOptionalValues_differentTypes() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.10", "100", "my.map.20", "200")).build();
        Optional<Map<Long, Integer>> opt = config.getOptionalValues("my.map", Long.class, Integer.class);
        assertTrue(opt.isPresent(), "Optional should be present for existing map");
        Map<Long, Integer> map = opt.get();
        assertEquals(2, map.size());
        assertEquals(100, map.get(10L));
        assertEquals(200, map.get(20L));
    }
}
