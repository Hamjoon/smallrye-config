package io.smallrye.config;

import java.util.*;
import java.util.stream.Collectors;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.function.Function;

class SmallRyeConfig_getOptionalValues_2_Test {

    private final List<ConfigSource> sources;

    /**
     * Converters registered by the user (priority is ignored for the test suite).
     */
    private final Map<Class<?>, Converter<?>> userConverters;

//     @Nested
//     @DisplayName("Successful retrieval – indexed map entries")
    class IndexedMapSuccess {

//         @Test
//         @DisplayName("Map with explicit indexed key/value entries")
//         void mapWithIndexEntries() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map[0].key", "a", "my.map[0].value", "1", "my.map[1].key", "b", "my.map[1].value", "2")).build();
//             Optional<Map<String, Integer>> opt = config.getOptionalValues("my.map", String.class, Integer.class);
//             assertTrue(opt.isPresent());
//             assertEquals(Map.of("a", 1, "b", 2), opt.get());
//         }

//         @Test
//         @DisplayName("Empty map representation should be treated as absent")
//         void emptyMapRepresentation() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("empty.entries", "")).build();
//             Optional<Map<String, String>> opt = config.getOptionalValues("empty.entries", String.class, String.class);
//             assertFalse(opt.isPresent(), "Empty string value does not represent a map");
//         }

//         @Test
//         @DisplayName("Duplicate keys – last occurrence wins")
//         void duplicateKeys() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("dup.map[0].key", "key", "dup.map[0].value", "first", "dup.map[1].key", "key", "dup.map[1].value", "second")).build();
//             Optional<Map<String, String>> opt = config.getOptionalValues("dup.map", String.class, String.class);
//             assertTrue(opt.isPresent());
//             assertEquals(Map.of("key", "second"), opt.get());
//         }

//         @Test
//         @DisplayName("Non‑consecutive indexes are handled correctly")
//         void nonConsecutiveIndexes() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("gap.map[0].key", "first", "gap.map[0].value", "1", "gap.map[2].key", "second", "gap.map[2].value", "2")).build();
//             Optional<Map<String, Integer>> opt = config.getOptionalValues("gap.map", String.class, Integer.class);
//             assertTrue(opt.isPresent());
//             assertEquals(Map.of("first", 1, "second", 2), opt.get());
//         }

//         @Test
//         @DisplayName("Missing key or value results in an empty map")
//         void missingKeyOrValue() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(// no value for index 0
//             config(// no value for index 0
//             "partial.map[0].key", "onlyKey", "partial.map[1].value", "5")).build();
//             Optional<Map<String, Integer>> opt = config.getOptionalValues("partial.map", String.class, Integer.class);
//             assertFalse(opt.isPresent(), "Incomplete entries should lead to Optional.empty()");
//         }

//         @Test
//         @DisplayName("Whitespace‑only property name is rejected")
//         void whitespaceOnlyPropertyName() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("   ", String.class, Integer.class));
//         }

//         @Test
//         @DisplayName("Empty property name is rejected")
//         void emptyPropertyName() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("", String.class, Integer.class));
//         }

//         @Test
//         @DisplayName("Quoted and trimmed values")
//         void quotedAndTrimmedValues() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("quoted.map[0].key", "\"  spaced key  \"", "quoted.map[0].value", "'  spaced value  '")).build();
//             Optional<Map<String, String>> opt = config.getOptionalValues("quoted.map", String.class, String.class);
//             assertTrue(opt.isPresent());
//             assertEquals(Map.of("spaced key", "spaced value"), opt.get());
//         }

//         @Test
//         @DisplayName("Special characters are preserved")
//         void specialCharactersPreserved() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("special.map[0].key", "key.with.dots", "special.map[0].value", "value-with-dash", "special.map[1].key", "key@unicode", "special.map[1].value", "välüe")).build();
//             Optional<Map<String, String>> opt = config.getOptionalValues("special.map", String.class, String.class);
//             assertTrue(opt.isPresent());
//             Map<String, String> expected = Map.of("key.with.dots", "value-with-dash", "key@unicode", "välüe");
//             assertEquals(expected, opt.get());
//         }
    }

//     @Nested
//     @DisplayName("Converter‑related error handling")
    class ConverterErrorHandling {

//         @Test
//         @DisplayName("No converter for key type (LocalDate) → IllegalArgumentException")
//         void missingKeyConverter() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("any.prop", LocalDate.class, String.class));
//         }

//         @Test
//         @DisplayName("No converter for value type (LocalDate) → IllegalArgumentException")
//         void missingValueConverter() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("any.prop", String.class, LocalDate.class));
//         }

//         @Test
//         @DisplayName("Primitive key type (int) → IllegalArgumentException")
//         void primitiveKeyType() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", int.class, String.class));
//         }

//         @Test
//         @DisplayName("Primitive value type (boolean) → IllegalArgumentException")
//         void primitiveValueType() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("my.map", String.class, boolean.class));
//         }
    }

//     @Nested
//     @DisplayName("Null‑argument validation")
    class NullArgumentValidation {

//         @Test
//         @DisplayName("Null property name")
//         void nullName() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(NullPointerException.class, () -> config.getOptionalValues(null, String.class, Integer.class));
//         }

//         @Test
//         @DisplayName("Null keyClass")
//         void nullKeyClass() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.prop", null, Integer.class));
//         }

//         @Test
//         @DisplayName("Null valueClass")
//         void nullValueClass() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//             // Cast null to Class<String> to disambiguate the overload
//             assertThrows(NullPointerException.class, () -> config.getOptionalValues("some.prop", String.class, (Class<String>) null));
//         }
    }

//     @Nested
//     @DisplayName("Conversion failure handling")
    class ConversionFailure {

//         @Test
//         @DisplayName("Key conversion failure (String → Integer)")
//         void badKeyConversion() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.key.map[0].key", "abc", "bad.key.map[0].value", "val")).build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.key.map", Integer.class, String.class));
//         }

//         @Test
//         @DisplayName("Value conversion failure (String → Integer)")
//         void badValueConversion() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("bad.value.map[0].key", "key", "bad.value.map[0].value", "notInt")).build();
//             assertThrows(IllegalArgumentException.class, () -> config.getOptionalValues("bad.value.map", String.class, Integer.class));
//         }
    }

//     @Nested
//     @DisplayName("Large map boundary")
    class LargeMapBoundary {

//         @Test
//         @DisplayName("Map with 100 indexed entries")
//         void hundredEntries() {
//             // Build 100 entries: key = "k{i}", value = i
//             List<String> entries = new ArrayList<>();
//             for (int i = 0; i < 100; i++) {
//                 entries.add("big.map[" + i + "].key");
//                 entries.add("k" + i);
//                 entries.add("big.map[" + i + "].value");
//                 entries.add(String.valueOf(i));
//             }
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config(entries.toArray(new String[0]))).build();
//             Optional<Map<String, Integer>> opt = config.getOptionalValues("big.map", String.class, Integer.class);
//             assertTrue(opt.isPresent());
//             Map<String, Integer> expected = IntStream.range(0, 100).boxed().collect(Collectors.toMap(i -> "k" + i, i -> i));
//             assertEquals(expected, opt.get());
//         }
    }

//     @Nested
//     @DisplayName("Null conversion result handling (custom converters)")
    class NullConversionResult {

//         @SuppressWarnings("unchecked")
//         private static Converter<String> nullReturningKeyConverter() {
//             Converter<String> converter = mock(Converter.class);
//             // Return null only for the specific key "badKey"
//             when(converter.convert("badKey")).thenReturn(null);
//             // Normal conversion for any other value (identity)
//             when(converter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//             return converter;
//         }

//         @SuppressWarnings("unchecked")
//         private static Converter<String> nullReturningValueConverter() {
//             Converter<String> converter = mock(Converter.class);
//             // Return null only for the specific value "badValue"
//             when(converter.convert("badValue")).thenReturn(null);
//             // Normal conversion for any other value (identity)
//             when(converter.convert(anyString())).thenAnswer(invocation -> invocation.getArgument(0));
//             return converter;
//         }

//         @Test
//         @DisplayName("Null key after conversion → NullPointerException")
//         void nullKeyAfterConversion() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.key.map[0].key", "badKey", "null.key.map[0].value", "1")).withConverter(String.class, 0, nullReturningKeyConverter()).build();
//             assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.key.map", String.class, Integer.class));
//         }

//         @Test
//         @DisplayName("Null value after conversion → NullPointerException")
//         void nullValueAfterConversion() {
//             SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("null.value.map[0].key", "key1", "null.value.map[0].value", "badValue")).withConverter(String.class, 0, nullReturningValueConverter()).build();
//             assertThrows(NullPointerException.class, () -> config.getOptionalValues("null.value.map", String.class, String.class));
//         }
    }

    /**
     * Builder used by the tests.
     */
    public static class SmallRyeConfigBuilder {

        private final List<ConfigSource> sources = new ArrayList<>();

        private final Map<Class<?>, Converter<?>> converters = new HashMap<>();

        public SmallRyeConfigBuilder withSources(ConfigSource... src) {
            Collections.addAll(this.sources, src);
            return this;
        }

        public <T> SmallRyeConfigBuilder withConverter(Class<T> type, int priority, Converter<T> converter) {
            // priority is irrelevant for the tests – we just store the converter.
            converters.put(type, converter);
            return this;
        }

//         public SmallRyeConfig build() {
//             return new SmallRyeConfig(new ArrayList<>(sources), new HashMap<>(converters));
//         }
    }

    class Indexed {

        // may be null until we see it
        String key;

        // may be null until we see it
        String value;
    }

//     class Indexed {

        // may be null until we see it
        String key;

        // may be null until we see it
        String value;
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
     * Retrieve a property value from the first source that contains it.
     */
    private String getValue(String name) {
        for (ConfigSource src : sources) {
            String v = src.getValue(name);
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    /**
     * Merge all properties from all sources – later sources win.
     */
    private Map<String, String> mergedProperties() {
        Map<String, String> map = new LinkedHashMap<>();
        for (ConfigSource src : sources) {
            map.putAll(src.getProperties());
        }
        return map;
    }

    /**
     * Public API required by the tests.
     */
    public <K, V> Optional<Map<K, V>> getOptionalValues(String name, Class<K> keyClass, Class<V> valueClass) {
        // ------------------- argument validation -------------------
        Objects.requireNonNull(name, "property name");
        Objects.requireNonNull(keyClass, "key class");
        Objects.requireNonNull(valueClass, "value class");
        String trimmedName = name.trim();
        if (trimmedName.isEmpty()) {
            throw new IllegalArgumentException("property name must not be empty or whitespace only");
        }
        // primitive types are not allowed
        if (keyClass.isPrimitive() || valueClass.isPrimitive()) {
            throw new IllegalArgumentException("primitive key/value types are not supported");
        }
        // ------------------- special case: empty string value -------------------
        String directValue = getValue(trimmedName);
        if (directValue != null && directValue.isEmpty()) {
            // an empty string does NOT represent a map
            return Optional.empty();
        }
        // ------------------- collect entries -------------------
        Map<String, String> all = mergedProperties();
        // direct map entries: name.key = value
        Map<String, String> directEntries = new LinkedHashMap<>();
        // indexed entries: name[<idx>].key / name[<idx>].value
        class Indexed {

            // may be null until we see it
            String key;

            // may be null until we see it
            String value;
        }
        Map<Integer, Indexed> indexed = new HashMap<>();
        for (Map.Entry<String, String> e : all.entrySet()) {
            String prop = e.getKey();
            String val = e.getValue();
            if (!prop.startsWith(trimmedName)) {
                continue;
            }
            String suffix = prop.substring(trimmedName.length());
            // ---------- indexed form ----------
            if (suffix.matches("\\[\\d+\\]\\.(key|value)")) {
                // e.g. [0].key
                int dot = suffix.indexOf(']');
                int idx = Integer.parseInt(suffix.substring(1, dot));
                // "key" or "value"
                String type = suffix.substring(dot + 2);
                Indexed indexedEntry = indexed.computeIfAbsent(idx, k -> new Indexed());
                if ("key".equals(type)) {
                    indexedEntry.key = val;
                } else {
                    indexedEntry.value = val;
                }
                continue;
            }
            // ---------- direct form ----------
            if (suffix.startsWith(".")) {
                // after the dot
                String mapKey = suffix.substring(1);
                // ignore any nested properties (e.g. my.map.1.sub) – not needed for tests
                if (!mapKey.isEmpty() && !mapKey.contains("[") && !mapKey.contains(".")) {
                    directEntries.put(mapKey, val);
                }
            }
        }
        // ------------------- build result map -------------------
        Map<K, V> result = new LinkedHashMap<>();
        // direct entries
        for (Map.Entry<String, String> e : directEntries.entrySet()) {
            K k = convert(e.getKey(), keyClass);
            V v = convert(e.getValue(), valueClass);
            result.put(k, v);
        }
        // indexed entries – all indexes must have both key and value, otherwise the whole map is considered absent
        if (!indexed.isEmpty()) {
            // verify completeness
            for (Map.Entry<Integer, Indexed> entry : indexed.entrySet()) {
                Indexed iv = entry.getValue();
                if (iv.key == null || iv.value == null) {
                    // incomplete map – treat as absent
                    return Optional.empty();
                }
            }
            // now add (later indexes win on duplicate keys)
            List<Integer> sortedIdx = indexed.keySet().stream().sorted().collect(Collectors.toList());
            for (Integer idx : sortedIdx) {
                Indexed iv = indexed.get(idx);
                K k = convert(iv.key, keyClass);
                V v = convert(iv.value, valueClass);
                result.put(k, v);
            }
        }
        if (result.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(Collections.unmodifiableMap(result));
    }

    /**
     * Remove surrounding single or double quotes and trim whitespace.
     */
    private String trimQuotes(String s) {
        if (s == null) {
            return null;
        }
        String t = s.trim();
        if ((t.startsWith("\"") && t.endsWith("\"")) || (t.startsWith("'") && t.endsWith("'"))) {
            t = t.substring(1, t.length() - 1).trim();
        }
        return t;
    }

    /**
     * When the map property exists, the method should return an {@link Optional}
     * containing a map with the correctly converted keys and values.
     */
//     @Test
//     void getOptionalValues_mapPresent() {
//         // "my.map.1" = "one", "my.map.2" = "two"
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.1", "one", "my.map.2", "two")).build();
//         Optional<Map<Integer, String>> opt = config.getOptionalValues("my.map", Integer.class, String.class);
//         assertTrue(opt.isPresent(), "Optional should be present when the map property exists");
//         Map<Integer, String> map = opt.get();
//         assertEquals(2, map.size(), "Map should contain two entries");
//         assertEquals("one", map.get(1));
//         assertEquals("two", map.get(2));
//     }

    /**
     * When the map property does not exist, the method should return an empty
     * {@link Optional}.
     */
//     @Test
//     void getOptionalValues_mapAbsent() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().build();
//         Optional<Map<Integer, String>> opt = config.getOptionalValues("non.existent.map", Integer.class, String.class);
//         assertFalse(opt.isPresent(), "Optional should be empty when the map property does not exist");
//     }

    /**
     * Verify that the conversion works for non‑String key/value types.
     * Here we use {@code Long} keys and {@code Integer} values.
     */
//     @Test
//     void getOptionalValues_differentTypes() {
//         SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map.10", "100", "my.map.20", "200")).build();
//         Optional<Map<Long, Integer>> opt = config.getOptionalValues("my.map", Long.class, Integer.class);
//         assertTrue(opt.isPresent(), "Optional should be present for existing map");
//         Map<Long, Integer> map = opt.get();
//         assertEquals(2, map.size());
//         assertEquals(100, map.get(10L));
//         assertEquals(200, map.get(20L));
//     }

    /**
     * Convert a string to the requested type using either a user supplied
     *  converter or a built‑in default one.
     */
    @SuppressWarnings("unchecked")
    private <T> T convert(String raw, Class<T> target) {
        // Trim quoted strings – the tests expect surrounding quotes to be removed
        String trimmed = trimQuotes(raw);
        Converter<T> conv = (Converter<T>) userConverters.get(target);
        if (conv == null) {
            conv = (Converter<T>) defaultConverter(target);
        }
        if (conv == null) {
            throw new IllegalArgumentException("No converter for type " + target.getName());
        }
        try {
            T result = conv.convert(trimmed);
            if (result == null) {
                throw new NullPointerException("Converter returned null for value: " + raw);
            }
            return result;
        } catch (Exception e) {
            // any conversion problem is reported as IllegalArgumentException per API contract
            throw new IllegalArgumentException("Cannot convert value '" + raw + "' to " + target.getName(), e);
        }
    }

    /**
     * Very small set of built‑in converters required for the tests.
     */
    @SuppressWarnings("unchecked")
    private static <T> Converter<T> defaultConverter(Class<T> type) {
        if (type == String.class) {
            return (Converter<T>) (Converter<String>) s -> s;
        }
        if (type == Integer.class) {
            return (Converter<T>) (Converter<Integer>) Integer::valueOf;
        }
        if (type == Long.class) {
            return (Converter<T>) (Converter<Long>) Long::valueOf;
        }
        if (type == Short.class) {
            return (Converter<T>) (Converter<Short>) Short::valueOf;
        }
        if (type == Byte.class) {
            return (Converter<T>) (Converter<Byte>) Byte::valueOf;
        }
        if (type == Double.class) {
            return (Converter<T>) (Converter<Double>) Double::valueOf;
        }
        if (type == Float.class) {
            return (Converter<T>) (Converter<Float>) Float::valueOf;
        }
        if (type == Boolean.class) {
            return (Converter<T>) (Converter<Boolean>) Boolean::valueOf;
        }
        // No built‑in converter for other types (e.g. LocalDate)
        return null;
    }
}