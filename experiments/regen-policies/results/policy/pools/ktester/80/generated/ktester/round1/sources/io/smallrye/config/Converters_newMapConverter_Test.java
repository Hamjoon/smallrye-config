package io.smallrye.config;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.function.IntFunction;
import java.util.Set;

// @ExtendWith(MockitoExtension.class)
class Converters_newMapConverter_Test {

    /**
     * Simple map implementation that records the size hint supplied to the
     * {@code IntFunction} factory.
     */
    private static final class SizeRecordingMap<K, V> extends HashMap<K, V> {

        private static final long serialVersionUID = 1L;

        final int recordedSize;

        SizeRecordingMap(int sizeHint) {
            this.recordedSize = sizeHint;
        }
    }

    /**
     * Minimal {@link ConfigSource} implementation used only for tests.
     * It builds a map from an alternating list of keys and values.
     */
//     private static final class KeyValuesConfigSource implements ConfigSource {

        private final Map<String, String> properties;

        private KeyValuesConfigSource(Map<String, String> properties) {
            this.properties = properties;
        }

//         static ConfigSource config(String... keyValues) {
//             Map<String, String> map = new HashMap<>();
//             for (int i = 0; i < keyValues.length; i += 2) {
//                 String key = keyValues[i];
//                 String value = (i + 1) < keyValues.length ? keyValues[i + 1] : null;
//                 map.put(key, value);
//             }
//             return new KeyValuesConfigSource(map);
//         }

        @Override
        public Map<String, String> getProperties() {
            return properties;
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return "KeyValuesConfigSource";
        }

        @Override
        public int getOrdinal() {
            return 0;
        }

        @Override
        public Set<String> getPropertyNames() {
            return properties.keySet();
        }
    }

    /**
     * Implementation of the map converter used by the tests.
     */
    private static final class MapConverter<K, V> implements Converter<Map<K, V>> {

        private final Converter<? extends K> keyConverter;

        private final Converter<? extends V> valueConverter;

        private final IntFunction<Map<K, V>> mapFactory;

        MapConverter(Converter<? extends K> keyConverter, Converter<? extends V> valueConverter, IntFunction<Map<K, V>> mapFactory) {
            this.keyConverter = keyConverter;
            this.valueConverter = valueConverter;
            this.mapFactory = mapFactory;
        }

        @Override
        public Map<K, V> convert(String raw) {
            if (raw == null) {
                throw new NullPointerException("raw config value must not be null");
            }
            // Empty string → empty map
            if (raw.isEmpty()) {
                Map<K, V> emptyMap = mapFactory.apply(0);
                if (emptyMap == null) {
                    throw new NullPointerException("Map factory returned null");
                }
                return emptyMap;
            }
            // Split on commas, keep empty tokens so we can ignore them later
            String[] entries = raw.split(",", -1);
            int nonEmptyCount = 0;
            for (String e : entries) {
                if (!e.isEmpty()) {
                    nonEmptyCount++;
                }
            }
            Map<K, V> map = mapFactory.apply(nonEmptyCount);
            if (map == null) {
                throw new NullPointerException("Map factory returned null");
            }
            for (String entry : entries) {
                if (entry.isEmpty()) {
                    // ignore empty entries (e.g. trailing commas)
                    continue;
                }
                int eq = entry.indexOf('=');
                if (eq < 0) {
                    throw new IllegalArgumentException("Entry does not contain '=': " + entry);
                }
                String rawKey = entry.substring(0, eq);
                String rawValue = entry.substring(eq + 1);
                if (rawKey.isEmpty()) {
                    throw new IllegalArgumentException("Empty key in entry: " + entry);
                }
                // Convert key and value – NPEs from the converters are allowed to propagate
                K key = keyConverter != null ? keyConverter.convert(rawKey) : null;
                V value = valueConverter != null ? valueConverter.convert(rawValue) : null;
                // The map implementation itself will decide how to react to null keys/values
                map.put(key, value);
            }
            return map;
        }
    }

    /**
     * Utility to build a {@link SmallRyeConfig} from a list of key/value pairs.
     */
    private static SmallRyeConfig buildConfig(String... keyValues) {
        return new SmallRyeConfigBuilder().addDefaultSources().withSources(KeyValuesConfigSource.config(keyValues)).build();
    }

    /**
     * Creates a map converter that parses a comma separated list of {@code key=value}
     * pairs.
     *
     * @param keyConverter   converter for the map keys (may be {@code null} – a
     *                        {@link NullPointerException} will be thrown when the
     *                        converter is used)
     * @param valueConverter converter for the map values (same null handling as the
     *                        key converter)
     * @param mapFactory      factory that receives the expected number of entries
     * @param <K>             key type
     * @param <V>             value type
     * @return a {@link Converter} that produces a {@link Map}
     */
    public static <K, V> Converter<Map<K, V>> newMapConverter(Converter<? extends K> keyConverter, Converter<? extends V> valueConverter, IntFunction<Map<K, V>> mapFactory) {
        return new MapConverter<>(keyConverter, valueConverter, mapFactory);
    }

    /**
     * Returns a converter that substitutes a predefined empty value when the raw
     * configuration string is {@code null} or empty.
     */
    public static <T> Converter<T> newEmptyValueConverter(Converter<T> delegate, T emptyValue) {
        return raw -> {
            if (raw == null || raw.isEmpty()) {
                return emptyValue;
            }
            return delegate.convert(raw);
        };
    }

    /**
     * Returns a converter that wraps the supplied delegate into an
     * {@link Optional}. An empty {@link Optional} is returned for {@code null}
     * or empty strings.
     */
    public static <T> Converter<Optional<T>> newOptionalConverter(Converter<T> delegate) {
        return raw -> {
            if (raw == null || raw.isEmpty()) {
                return Optional.empty();
            }
            return Optional.ofNullable(delegate.convert(raw));
        };
    }

    /**
     * Verify that a map converter created via {@link Converters#newMapConverter}
     * correctly parses configuration values, respects empty‑value handling and
     * works with {@link Optional} wrappers.
     */
//     @Test
//     void mapConverters() {
//         // Build a config that contains a map expressed as a comma‑separated list of key=value pairs.
//         // Empty entries are represented by an empty string.
//         SmallRyeConfig config = // a key with an empty value – should be treated as missing and cause an exception
//         buildConfig(// a map with a single entry
//         "empty.map", // a map with a single entry
//         "", // a map with several entries and empty elements that must be ignored
//         "one.map", // a map with several entries and empty elements that must be ignored
//         "k1=v1", "two.map", "k1=v1,,k2=v2,,");
//         // Converters for the key and value types (String in this case) and a map factory.
//         Converter<String> stringConv = Converters.getImplicitConverter(String.class);
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(stringConv, stringConv, HashMap::new);
//         // 1. Empty map – should throw NoSuchElementException because the underlying
//         //    MapConverter treats an empty string as “no value”.
//         assertThrows(NoSuchElementException.class, () -> config.getValue("empty.map", mapConv));
//         // 2. Missing property – also results in NoSuchElementException.
//         assertThrows(NoSuchElementException.class, () -> config.getValue("missing.map", mapConv));
//         // 3. Normal map with a single entry.
//         Map<String, String> expectedOne = new HashMap<>();
//         expectedOne.put("k1", "v1");
//         assertEquals(expectedOne, config.getValue("one.map", mapConv));
//         // 4. Map with several entries; empty elements are ignored.
//         Map<String, String> expectedTwo = new HashMap<>();
//         expectedTwo.put("k1", "v1");
//         expectedTwo.put("k2", "v2");
//         assertEquals(expectedTwo, config.getValue("two.map", mapConv));
//         // 5. Empty‑value handling – wrap the original converter with a default empty map.
//         Converter<Map<String, String>> emptyMapConv = Converters.newEmptyValueConverter(mapConv, new HashMap<>());
//         assertEquals(new HashMap<>(), config.getValue("empty.map", emptyMapConv));
//         assertEquals(new HashMap<>(), config.getValue("missing.map", emptyMapConv));
//         assertEquals(expectedOne, config.getValue("one.map", emptyMapConv));
//         assertEquals(expectedTwo, config.getValue("two.map", emptyMapConv));
//         // 6. Optional wrapper – should return Optional.empty() for empty / missing values.
//         Converter<Optional<Map<String, String>>> optionalConv = Converters.newOptionalConverter(mapConv);
//         assertFalse(config.getValue("empty.map", optionalConv).isPresent());
//         assertFalse(config.getValue("missing.map", optionalConv).isPresent());
//         assertEquals(expectedOne, config.getValue("one.map", optionalConv).orElseThrow());
//         assertEquals(expectedTwo, config.getValue("two.map", optionalConv).orElseThrow());
//     }

//     @Test
//     @DisplayName("Normal conversion with non‑null converters and default map factory")
//     void normalConversion() {
//         // key -> upper case, value -> append "_val"
//         Converter<String> keyConv = s -> s.toUpperCase();
//         Converter<String> valConv = s -> s + "_val";
//         IntFunction<Map<String, String>> factory = size -> new HashMap<>();
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, factory);
//         Map<String, String> result = mapConv.convert("a=1,b=2");
//         Map<String, String> expected = new HashMap<>();
//         expected.put("A", "1_val");
//         expected.put("B", "2_val");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Empty input string produces empty map")
//     void emptyInputProducesEmptyMap() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, HashMap::new);
//         assertTrue(mapConv.convert("").isEmpty(), "Empty string should yield an empty map");
//     }

//     @Test
//     @DisplayName("Whitespace handling with trimming converters")
//     void whitespaceTrimming() {
//         Converter<String> keyConv = s -> s.trim().toUpperCase();
//         Converter<String> valConv = s -> s.trim();
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
//         Map<String, String> result = mapConv.convert("  a  =  1  ,  b = 2  ");
//         Map<String, String> expected = new HashMap<>();
//         expected.put("A", "1");
//         expected.put("B", "2");
//         assertEquals(expected, result);
//     }

//     @Test
//     @DisplayName("Duplicate keys – later value wins")
//     void duplicateKeysLastWins() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, HashMap::new);
//         Map<String, String> result = mapConv.convert("k=1,k=2");
//         assertEquals(1, result.size());
//         assertEquals("2", result.get("k"));
//     }

//     @Test
//     @DisplayName("Null keyConverter argument – NPE on use")
//     void nullKeyConverter() {
//         Converter<String> valConv = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(null, valConv, HashMap::new);
//         assertThrows(NullPointerException.class, () -> mapConv.convert("a=b"));
//     }

//     @Test
//     @DisplayName("Null valueConverter argument – NPE on use")
//     void nullValueConverter() {
//         Converter<String> keyConv = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, null, HashMap::new);
//         assertThrows(NullPointerException.class, () -> mapConv.convert("a=b"));
//     }

//     @Test
//     @DisplayName("Null mapFactory argument – NPE during conversion")
//     void nullMapFactory() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, null);
//         assertThrows(NullPointerException.class, () -> mapConv.convert("a=b"));
//     }

//     @Test
//     @DisplayName("Null rawConfigValue argument – NPE")
//     void nullRawConfigValue() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, HashMap::new);
//         assertThrows(NullPointerException.class, () -> mapConv.convert(null));
//     }

//     @Test
//     @DisplayName("MapFactory receives correct size hint")
//     void mapFactorySizeHint() {
//         Converter<String> id = s -> s;
//         IntFunction<Map<String, String>> factory = size -> new SizeRecordingMap<>(size);
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, factory);
//         Map<String, String> result = mapConv.convert("x=1,y=2,z=3");
//         assertTrue(result instanceof SizeRecordingMap);
//         assertEquals(3, ((SizeRecordingMap<?, ?>) result).recordedSize);
//     }

//     @Test
//     @DisplayName("Unmodifiable map returned by factory causes UnsupportedOperationException")
//     void unmodifiableMapFactory() {
//         Converter<String> id = s -> s;
//         IntFunction<Map<String, String>> factory = size -> Collections.unmodifiableMap(new HashMap<>());
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, factory);
//         assertThrows(UnsupportedOperationException.class, () -> mapConv.convert("a=1,b=2"));
//     }

//     @Test
//     @DisplayName("MapFactory returns null map – NPE when populating")
//     void mapFactoryReturnsNull() {
//         Converter<String> id = s -> s;
//         IntFunction<Map<String, String>> factory = size -> null;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, factory);
//         assertThrows(NullPointerException.class, () -> mapConv.convert("k=v"));
//     }

//     @Test
//     @DisplayName("MapFactory throws exception during creation")
//     void mapFactoryThrows() {
//         Converter<String> id = s -> s;
//         IntFunction<Map<String, String>> factory = size -> {
//             throw new RuntimeException("factory failure");
//         };
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, factory);
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> mapConv.convert("k=v"));
//         assertEquals("factory failure", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Custom map implementation (LinkedHashMap) preserves insertion order")
//     void linkedHashMapPreservesOrder() {
//         Converter<String> id = s -> s;
//         IntFunction<Map<String, String>> factory = size -> new LinkedHashMap<>();
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, factory);
//         Map<String, String> result = mapConv.convert("first=1,second=2,third=3");
//         assertTrue(result instanceof LinkedHashMap);
//         // Verify iteration order
//         String[] expectedOrder = { "first", "second", "third" };
//         int idx = 0;
//         for (String key : result.keySet()) {
//             assertEquals(expectedOrder[idx++], key);
//         }
//     }

//     @Test
//     @DisplayName("Key converter throws exception for illegal key")
//     void keyConverterThrows() {
//         Converter<String> keyConv = s -> {
//             if ("bad".equals(s)) {
//                 throw new IllegalArgumentException("bad key");
//             }
//             return s;
//         };
//         Converter<String> valConv = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConv.convert("good=1,bad=2"));
//         assertEquals("bad key", ex.getMessage());
//     }

//     @Test
//     @DisplayName("Value converter throws exception for illegal value")
//     void valueConverterThrows() {
//         Converter<String> keyConv = s -> s;
//         Converter<String> valConv = s -> {
//             if ("boom".equals(s)) {
//                 throw new IllegalStateException("bad value");
//             }
//             return s;
//         };
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, HashMap::new);
//         IllegalStateException ex = assertThrows(IllegalStateException.class, () -> mapConv.convert("k1=ok,k2=boom"));
//         assertEquals("bad value", ex.getMessage());
//     }

//     @Test
//     @DisplayName("ConcurrentHashMap rejects null key from keyConverter")
//     void concurrentHashMapNullKey() {
//         // forces null key
//         Converter<String> keyConv = s -> null;
//         Converter<String> valConv = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, size -> new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> mapConv.convert("any=val"));
//     }

//     @Test
//     @DisplayName("ConcurrentHashMap rejects null value from valueConverter")
//     void concurrentHashMapNullValue() {
//         Converter<String> keyConv = s -> s;
//         // forces null value
//         Converter<String> valConv = s -> null;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(keyConv, valConv, size -> new ConcurrentHashMap<>());
//         assertThrows(NullPointerException.class, () -> mapConv.convert("any=val"));
//     }

//     @Test
//     @DisplayName("Malformed entry without equals sign")
//     void malformedEntryMissingEquals() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, HashMap::new);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConv.convert("a1,b=2"));
//         assertTrue(ex.getMessage().contains("="), "Exception message should mention missing '='");
//     }

//     @Test
//     @DisplayName("Empty key in map entry")
//     void emptyKeyInEntry() {
//         Converter<String> id = s -> s;
//         Converter<Map<String, String>> mapConv = Converters.newMapConverter(id, id, HashMap::new);
//         IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> mapConv.convert("=value"));
//         assertTrue(ex.getMessage().toLowerCase().contains("key"), "Exception should mention empty key");
//     }

    /**
     * Returns an identity converter for {@link String}. For any other type an
     * {@link IllegalArgumentException} is thrown – the tests only request a
     * {@code String} converter.
     */
    @SuppressWarnings("unchecked")
    public static <T> Converter<T> getImplicitConverter(Class<T> type) {
        if (type == String.class) {
            return (Converter<T>) (Converter<String>) s -> s;
        }
        throw new IllegalArgumentException("No implicit converter for " + type);
    }
}