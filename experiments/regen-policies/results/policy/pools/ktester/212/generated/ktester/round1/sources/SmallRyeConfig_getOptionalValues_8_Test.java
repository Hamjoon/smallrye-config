package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import org.junit.jupiter.api.*;
import java.util.function.Function;
import org.eclipse.microprofile.config.spi.ConfigSource;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getOptionalValues_8_Test {

    /**
     * Shortcut to build a {@link SmallRyeConfig} with the given key/value pairs.
     */
    private SmallRyeConfig buildConfig(Map<String, String> kv) {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        kv.forEach((k, v) -> builder.withSources(config(k, v)));
        return builder.build();
    }

    /**
     * Creates a simple {@link Converter} from a lambda.
     */
    private <T> Converter<T> converter(java.util.function.Function<String, T> fn) {
        return fn::apply;
    }

    /**
     * Minimal {@link ConfigSource} that returns a single property.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            private final Map<String, String> map = Collections.singletonMap(key, value);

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
     * When there are no indexed keys for the given property name, the method should fall back to the
     * legacy map converter and return an {@link Optional} containing a map whose values are collections
     * created by the supplied {@code collectionFactory}.
     */
    @Test
    void getOptionalValues_legacyMapConverter() {
        // property "my.map" = "a=1,b=2"
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map", "a=1,b=2")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>();
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("my.map", keyConverter, valueConverter, mapFactory, collectionFactory);
        assertTrue(opt.isPresent(), "Optional should be present when property exists");
        Map<String, List<Integer>> result = opt.get();
        assertEquals(2, result.size(), "Map should contain two entries");
        assertEquals(List.of(1), result.get("a"));
        assertEquals(List.of(2), result.get("b"));
    }

    /**
     * When indexed keys are present (e.g. {@code my.map[0].key}, {@code my.map[0].value}, …),
     * the method should return a map built from those indexed entries.
     */
    @Test
    void getOptionalValues_indexedKeys() {
        // Provide indexed representation of a map
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("my.map[0].key", "a"), config("my.map[0].value", "1"), config("my.map[1].key", "b"), config("my.map[1].value", "2")).build();
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<Integer> valueConverter = config.getConverter(Integer.class).orElseThrow();
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collectionFactory = size -> new ArrayList<>();
        Optional<Map<String, List<Integer>>> opt = config.getOptionalValues("my.map", keyConverter, valueConverter, mapFactory, collectionFactory);
        assertTrue(opt.isPresent(), "Optional should be present when indexed keys exist");
        Map<String, List<Integer>> result = opt.get();
        assertEquals(2, result.size(), "Map should contain two entries");
        assertEquals(List.of(1), result.get("a"));
        assertEquals(List.of(2), result.get("b"));
    }

    @Test
    void emptyKeys_legacyMapConverter_returnsEmptyOptional_whenPropertyAbsent() {
        // No indexed keys and no legacy property "my.map"
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        Optional<Map<String, List<Integer>>> opt = cfg.getOptionalValues("my.map", keyConv, valConv, mapFactory, collFactory);
        assertTrue(opt.isEmpty(), "Optional should be empty when no property exists");
    }

    @Test
    void emptyKeys_legacyMapConverter_returnsPopulatedOptional_whenLegacyPropertyExists() {
        // Legacy raw value "true,false" for property "legacy.map"
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("legacy.map", "true,false")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Boolean> valConv = converter(Boolean::valueOf);
        IntFunction<Map<String, Set<Boolean>>> mapFactory = size -> new HashMap<>();
        IntFunction<Set<Boolean>> collFactory = size -> new HashSet<>();
        Optional<Map<String, Set<Boolean>>> opt = cfg.getOptionalValues("legacy.map", keyConv, valConv, mapFactory, collFactory);
        assertTrue(opt.isPresent(), "Optional should be present when legacy property can be converted");
        Map<String, Set<Boolean>> map = opt.get();
        assertEquals(Set.of(true), map.get("true"));
        assertEquals(Set.of(false), map.get("false"));
    }

//     @Test
//     void indexedKeys_buildsMapWithTreeMapFactory() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers[1].host", "host1"), config("servers[1].host", "host2"), config("servers[2].host", "host3")).build();
//         Converter<Integer> keyConv = converter(Integer::valueOf);
//         Converter<String> valConv = converter(s -> s);
//         IntFunction<Map<Integer, List<String>>> mapFactory = size -> new TreeMap<>();
//         IntFunction<List<String>> collFactory = size -> new ArrayList<>();
//         Optional<TreeMap<Integer, List<String>>> opt = cfg.getOptionalValues("servers", keyConv, valConv, mapFactory, collFactory);
//         assertTrue(opt.isPresent());
//         TreeMap<Integer, List<String>> map = opt.get();
//         assertEquals(List.of("host1", "host2"), map.get(1));
//         assertEquals(List.of("host3"), map.get(2));
//     }

    @Test
    void indexedKeys_groupsMultipleValuesPerKey() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("features[alpha].value", "1.1"), config("features[alpha].value", "2.2"), config("features[beta].value", "3.3")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Double> valConv = converter(Double::valueOf);
        IntFunction<Map<String, Set<Double>>> mapFactory = size -> new HashMap<>();
        IntFunction<Set<Double>> collFactory = size -> new HashSet<>();
        Optional<Map<String, Set<Double>>> opt = cfg.getOptionalValues("features", keyConv, valConv, mapFactory, collFactory);
        assertTrue(opt.isPresent());
        Map<String, Set<Double>> map = opt.get();
        assertEquals(Set.of(1.1, 2.2), map.get("alpha"));
        assertEquals(Set.of(3.3), map.get("beta"));
    }

    @Test
    void indexedKeys_keyConverterThrows_propagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers[bad].host", "x")).build();
        Converter<Integer> badKeyConv = converter(s -> {
            throw new NumberFormatException("bad key");
        });
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NumberFormatException.class, () -> cfg.getOptionalValues("servers", badKeyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void indexedKeys_valueConverterThrows_propagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("thresholds[low]", "NaN")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Double> badValConv = converter(s -> {
            if ("NaN".equals(s)) {
                throw new NumberFormatException("bad value");
            }
            return Double.valueOf(s);
        });
        IntFunction<Map<String, Set<Double>>> mapFactory = size -> new HashMap<>();
        IntFunction<Set<Double>> collFactory = size -> new HashSet<>();
        assertThrows(NumberFormatException.class, () -> cfg.getOptionalValues("thresholds", keyConv, badValConv, mapFactory, collFactory));
    }

//     @Test
//     void indexedKeys_duplicateConvertedKeys_mergeCollections() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("Roles[ADMIN].perm", "read"), config("Roles[admin].perm", "write")).build();
//         Converter<String> keyConv = converter(String::toLowerCase);
//         Converter<String> valConv = converter(s -> s);
//         IntFunction<Map<String, List<String>>> mapFactory = size -> new LinkedHashMap<>();
//         IntFunction<List<String>> collFactory = size -> new ArrayList<>();
//         Optional<LinkedHashMap<String, List<String>>> opt = cfg.getOptionalValues("Roles", keyConv, valConv, mapFactory, collFactory);
//         assertTrue(opt.isPresent());
//         Map<String, List<String>> map = opt.get();
//         assertEquals(List.of("read", "write"), map.get("admin"));
//     }

//     @Test
//     void indexedKeys_customMapFactory_preservesInsertionOrder() {
//         SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("endpoints[10].path", "/a"), config("endpoints[5].path", "/b"), config("endpoints[5].path", "/c"), config("endpoints[20].path", "/d")).build();
//         Converter<Integer> keyConv = converter(Integer::valueOf);
//         Converter<String> valConv = converter(s -> s);
//         IntFunction<Map<Integer, List<String>>> mapFactory = size -> new LinkedHashMap<>();
//         IntFunction<List<String>> collFactory = size -> new ArrayList<>();
//         Optional<LinkedHashMap<Integer, List<String>>> opt = cfg.getOptionalValues("endpoints", keyConv, valConv, mapFactory, collFactory);
//         assertTrue(opt.isPresent());
//         LinkedHashMap<Integer, List<String>> map = opt.get();
//         List<Integer> order = new ArrayList<>(map.keySet());
//         assertEquals(List.of(10, 5, 20), order, "Insertion order must be preserved");
//         assertEquals(List.of("/a"), map.get(10));
//         assertEquals(List.of("/b", "/c"), map.get(5));
//         assertEquals(List.of("/d"), map.get(20));
//     }

    @Test
    void nullKeyConverter_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.test", null, valConv, mapFactory, collFactory));
    }

    @Test
    void nullValueConverter_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = converter(s -> s);
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.test", keyConv, null, mapFactory, collFactory));
    }

    @Test
    void indexedKeys_preferIndexedOverLegacyProperty() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("mixed.map[a].0", "1"), config("mixed.map[a].1", "2"), config("mixed.map[b].0", "3"), // legacy raw property that should be ignored
        config("mixed.map", "10,20")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        Optional<Map<String, List<Integer>>> opt = cfg.getOptionalValues("mixed.map", keyConv, valConv, mapFactory, collFactory);
        assertTrue(opt.isPresent());
        Map<String, List<Integer>> map = opt.get();
        assertEquals(List.of(1, 2), map.get("a"));
        assertEquals(List.of(3), map.get("b"));
        assertFalse(map.containsKey("10"));
    }

    @Test
    void indexedKeys_collectionFactoryReturnsEmptyImmutableCollection() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("empty.collections[first].value", "x"), config("empty.collections[second].value", "y")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> Collections.emptyList();
        Optional<Map<String, List<String>>> opt = cfg.getOptionalValues("empty.collections", keyConv, valConv, mapFactory, collFactory);
        assertTrue(opt.isPresent());
        Map<String, List<String>> map = opt.get();
        assertTrue(map.get("first").isEmpty());
        assertTrue(map.get("second").isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> map.get("first").add("z"));
    }

    @Test
    void nullName_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues(null, keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void nullMapFactory_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("test.map", keyConv, valConv, null, collFactory));
    }

    @Test
    void nullCollectionFactory_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("test.map", keyConv, valConv, mapFactory, null));
    }

    @Test
    void mapFactoryReturnsNull_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.map[a].0", "1")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        // returns null
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> null;
        IntFunction<List<Integer>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.map", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void collectionFactoryReturnsNull_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.collection[key].0", "1")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<Integer> valConv = converter(Integer::valueOf);
        IntFunction<Map<String, List<Integer>>> mapFactory = size -> new HashMap<>();
        // returns null
        IntFunction<List<Integer>> collFactory = size -> null;
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.collection", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void mapFactoryReturnsUnmodifiableMap_throwsUnsupportedOperation() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("unmod.map[1].value", "x")).build();
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> Collections.unmodifiableMap(new HashMap<>());
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(UnsupportedOperationException.class, () -> cfg.getOptionalValues("unmod.map", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void collectionFactoryReturnsUnmodifiableCollection_throwsUnsupportedOperation() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("unmod.collection[foo].value", "bar")).build();
        Converter<String> keyConv = converter(s -> s);
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<String, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> Collections.unmodifiableList(new ArrayList<>());
        assertThrows(UnsupportedOperationException.class, () -> cfg.getOptionalValues("unmod.collection", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void keyConverterReturnsNullWithTreeMap_throwsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("null.key[foo].value", "bar")).build();
        // always null
        Converter<String> keyConv = converter(s -> null);
        Converter<String> valConv = converter(s -> s);
        IntFunction<Map<String, List<String>>> mapFactory = size -> new TreeMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        assertThrows(NullPointerException.class, () -> cfg.getOptionalValues("null.key", keyConv, valConv, mapFactory, collFactory));
    }

    @Test
    void valueConverterThrowsCustomRuntimeException_propagates() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("runtime.error[1].value", "any")).build();
        Converter<Integer> keyConv = converter(Integer::valueOf);
        Converter<String> badValConv = converter(s -> {
            throw new IllegalStateException("conversion failed");
        });
        IntFunction<Map<Integer, List<String>>> mapFactory = size -> new HashMap<>();
        IntFunction<List<String>> collFactory = size -> new ArrayList<>();
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getOptionalValues("runtime.error", keyConv, badValConv, mapFactory, collFactory));
        assertEquals("conversion failed", ex.getMessage());
    }
}