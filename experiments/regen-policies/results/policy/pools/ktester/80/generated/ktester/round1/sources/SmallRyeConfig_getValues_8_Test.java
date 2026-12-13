package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Collectors;
import org.junit.jupiter.api.*;
import org.mockito.Mockito;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.eclipse.microprofile.config.spi.ConfigSource;
import io.smallrye.config._private.ConfigMessages;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_8_Test {

    private SmallRyeConfig config;

    @BeforeEach
    void setupBeforeEach() {
        // Build a SmallRyeConfig instance with a simple in‑memory source.
        config = new SmallRyeConfigBuilder().withSources(// Map entries representing a map of collections:
        //   my.map.key1 = a,b,c
        //   my.map.key2 = d
        config("my.map.key1", "a,b,c"), config("my.map.key2", "d")).build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference – helps the GC in long test suites.
        config = null;
    }

    static List<Arguments> nullArgumentProvider() {
        Converter<String> okConv = (Converter<String>) s -> s;
        IntFunction<Map<String, List<String>>> okMapFact = HashMap::new;
        IntFunction<List<String>> okCollFact = size -> new ArrayList<>(size);
        return List.of(Arguments.of(null, okConv, okConv, okMapFact, okCollFact), Arguments.of("some.prop", null, okConv, okMapFact, okCollFact), Arguments.of("some.prop", okConv, null, okMapFact, okCollFact), Arguments.of("some.prop", okConv, okConv, null, okCollFact), Arguments.of("some.prop", okConv, okConv, okMapFact, null));
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} exposing a single property.
     */
    private static ConfigSource config(String name, String value) {
        return new ConfigSource() {

            private final Map<String, String> map = Collections.singletonMap(name, value);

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
                return "test-source-" + name;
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
     * Verify that {@code getValues} correctly converts a map whose values are
     * comma‑separated strings into a {@code Map<K, C>} where the collection
     * type is supplied by the caller.
     */
    @Test
    void getValues_mapOfCollections_success() {
        // Converters for the key (String) and the value (String) – the built‑in
        // String converter simply returns the input unchanged.
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        // Factories for the map and the collection instances.
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        // Invoke the focal method.
        Map<String, List<String>> result = config.getValues("my.map", keyConverter, valueConverter, mapFactory, collectionFactory);
        // Expected map content.
        Map<String, List<String>> expected = new HashMap<>();
        expected.put("key1", List.of("a", "b", "c"));
        expected.put("key2", List.of("d"));
        assertEquals(expected, result);
    }

    /**
     * When the requested property does not exist, the method should throw
     * {@link java.util.NoSuchElementException}.
     */
    @Test
    void getValues_missingProperty_throwsNoSuchElementException() {
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(java.util.NoSuchElementException.class, () -> config.getValues("non.existent", keyConverter, valueConverter, mapFactory, collectionFactory));
    }

    @Test
    void getValues_missingProperty_emptyIndexedKeys_throwsNoSuchElementException() {
        Converter<String> keyConverter = config.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = config.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> config.getValues("non.existent.property", keyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals(ConfigMessages.msg.propertyNotFound("non.existent.property"), ex.getMessage());
    }

    @Test
    void getValues_missingProperty_indexedKeysPresent_buildsMapOfCollections() {
        // Build a config that contains map keys (servers.server1 → servers[0] …) and indexed values.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.server1", "servers[0]"), config("servers.server2", "servers[1]"), config("servers[0]", "http://host1,http://host2"), config("servers[1]", "http://host3")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Map<String, List<String>> result = cfg.getValues("servers", keyConverter, valueConverter, mapFactory, collectionFactory);
        Map<String, List<String>> expected = new LinkedHashMap<>();
        expected.put("server1", List.of("http://host1", "http://host2"));
        expected.put("server2", List.of("http://host3"));
        assertEquals(expected, result);
    }

    @Test
    void getValues_keyConverterThrows_propagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.server1", "servers[0]"), config("servers[0]", "http://host1")).build();
        Converter<String> failingKeyConverter = s -> {
            throw new IllegalArgumentException("invalid key");
        };
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> cfg.getValues("servers", failingKeyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals("invalid key", ex.getMessage());
    }

    @Test
    void getValues_valueConverterThrows_propagatesException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.server1", "servers[0]"), config("servers[0]", "http://host1")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> failingValueConverter = s -> {
            throw new IllegalStateException("cannot convert value");
        };
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getValues("servers", keyConverter, failingValueConverter, mapFactory, collectionFactory));
        assertEquals("cannot convert value", ex.getMessage());
    }

    @Test
    void getValues_customMapFactory_TreeMap_preservesOrder() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.settings.db.user", "sa"), config("app.settings.db.url", "jdbc:h2:mem:test")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, String>> mapFactory = size -> new TreeMap<>();
        // Use the overload that does not require a collectionFactory for a simple Map<K,V>
        Map<String, String> result = cfg.getValues("app.settings", keyConverter, valueConverter, mapFactory);
        // TreeMap should be sorted by natural key order.
        Map<String, String> expected = new TreeMap<>();
        expected.put("db.url", "jdbc:h2:mem:test");
        expected.put("db.user", "sa");
        assertEquals(expected, result);
        assertTrue(result instanceof TreeMap, "Result map should be a TreeMap");
    }

    @Test
    void getValues_customCollectionFactory_LinkedHashSet_preservesInsertionOrder() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.server1", "servers[0]"), config("servers.server2", "servers[1]"), config("servers[0]", "http://host1,http://host2"), config("servers[1]", "http://host3")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, Set<String>>> mapFactory = HashMap::new;
        IntFunction<Set<String>> collectionFactory = LinkedHashSet::new;
        Map<String, Set<String>> result = cfg.getValues("servers", keyConverter, valueConverter, mapFactory, collectionFactory);
        // Verify insertion order inside each set.
        Iterator<String> it = result.get("server1").iterator();
        assertEquals("http://host1", it.next());
        assertEquals("http://host2", it.next());
        assertEquals(Set.of("http://host3"), result.get("server2"));
    }

    @Test
    void getValues_indexedKeyNestedMissing_propagatesNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(// No definition for servers[0]
        config("servers.server1", "servers[0]")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        NoSuchElementException ex = assertThrows(NoSuchElementException.class, () -> cfg.getValues("servers", keyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals(ConfigMessages.msg.propertyNotFound("servers[0]"), ex.getMessage());
    }

    @Test
    void getValues_indexedKeyPresentEmptyCollection_returnsEmptyList() {
        // Map entry points to an indexed property that exists but has no values.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("emptyGroup.groupA", "emptyGroup[0]"), config("emptyGroup[0]", "")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        // The collectionFactory will be called, but the underlying getValues for the
        // indexed property returns an empty collection because the value is empty.
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        Map<String, List<String>> result = cfg.getValues("emptyGroup", keyConverter, valueConverter, mapFactory, collectionFactory);
        assertEquals(1, result.size());
        assertTrue(result.containsKey("groupA"));
        assertTrue(result.get("groupA").isEmpty(), "Expected an empty list for groupA");
    }

    @ParameterizedTest
    @MethodSource("nullArgumentProvider")
    void getValues_nullArguments_throwsNullPointerException(String name, Converter<String> keyConv, Converter<String> valConv, IntFunction<Map<String, List<String>>> mapFact, IntFunction<List<String>> collFact) {
        assertThrows(NullPointerException.class, () -> config.getValues(name, keyConv, valConv, mapFact, collFact));
    }

    @Test
    void getValues_mapFactoryReturnsNull_throwsNullPointerException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("prop.with.map.key1", "prop.with.map[0]"), config("prop.with.map[0]", "value")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        // mapFactory deliberately returns null.
        IntFunction<Map<String, List<String>>> mapFactory = size -> null;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> cfg.getValues("prop.with.map", keyConverter, valueConverter, mapFactory, collectionFactory));
        // The exact message is not defined by the API – we only assert that NPE occurs.
        assertNotNull(ex.getMessage());
    }

    @Test
    void getValues_mapFactoryThrows_exceptionPropagates() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("prop.with.failing.map.key1", "prop.with.failing.map[0]"), config("prop.with.failing.map[0]", "value")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = size -> {
            throw new IllegalStateException("factory fail");
        };
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> cfg.getValues("prop.with.failing.map", keyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals("factory fail", ex.getMessage());
    }

    @Test
    void getValues_mapCollectionKeysContainsNullKey_throwsNullPointerException() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("prop.with.null.key.someKey", "value")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        // Stub getMapIndexedKeys to return a map with a null key.
        Map<String, String> malformed = new HashMap<>();
        malformed.put(null, "prop.with.null.key[0]");
        Mockito.doReturn(malformed).when(spy).getMapIndexedKeys("prop.with.null.key");
        Converter<String> keyConverter = spy.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = spy.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> spy.getValues("prop.with.null.key", keyConverter, valueConverter, mapFactory, collectionFactory));
    }

    @Test
    void getValues_mapCollectionKeysContainsNullValue_throwsNullPointerException() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("prop.with.null.value.key1", "value")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        Map<String, String> malformed = new HashMap<>();
        malformed.put("key1", null);
        Mockito.doReturn(malformed).when(spy).getMapIndexedKeys("prop.with.null.value");
        Converter<String> keyConverter = spy.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = spy.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        assertThrows(NullPointerException.class, () -> spy.getValues("prop.with.null.value", keyConverter, valueConverter, mapFactory, collectionFactory));
    }

    @Test
    void getValues_collectionFactoryReturnsNull_nestedCall_throwsNullPointerException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("prop.with.null.collection.key1", "prop.with.null.collection[0]"), config("prop.with.null.collection[0]", "value")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        // mapFactory is fine.
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        // collectionFactory deliberately returns null.
        IntFunction<List<String>> collectionFactory = size -> null;
        assertThrows(NullPointerException.class, () -> cfg.getValues("prop.with.null.collection", keyConverter, valueConverter, mapFactory, collectionFactory));
    }

    @Test
    void getValues_keyConverterThrowsNullPointerException_propagates() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.server1", "servers[0]"), config("servers[0]", "http://host1")).build();
        Converter<String> keyConverter = s -> {
            throw new NullPointerException("key NPE");
        };
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        NullPointerException ex = assertThrows(NullPointerException.class, () -> cfg.getValues("servers", keyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals("key NPE", ex.getMessage());
    }

    @Test
    void getValues_getMapIndexedKeysThrows_exceptionPropagates() {
        SmallRyeConfig real = new SmallRyeConfigBuilder().withSources(config("prop.with.broken.mapKeys.key1", "prop.with.broken.mapKeys[0]")).build();
        SmallRyeConfig spy = Mockito.spy(real);
        Mockito.doThrow(new IllegalStateException("mapKeys failure")).when(spy).getMapIndexedKeys("prop.with.broken.mapKeys");
        Converter<String> keyConverter = spy.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = spy.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, List<String>>> mapFactory = HashMap::new;
        IntFunction<List<String>> collectionFactory = size -> new ArrayList<>(size);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> spy.getValues("prop.with.broken.mapKeys", keyConverter, valueConverter, mapFactory, collectionFactory));
        assertEquals("mapKeys failure", ex.getMessage());
    }

    @Test
    void getValues_successfulDirectMapRetrieval_returnsMapFromGetValue() {
        // Build a config where the direct map can be resolved without entering the catch block.
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("app.settings.db.url", "jdbc:h2:mem:test"), config("app.settings.db.user", "sa")).build();
        Converter<String> keyConverter = cfg.getConverter(String.class).orElseThrow();
        Converter<String> valueConverter = cfg.getConverter(String.class).orElseThrow();
        IntFunction<Map<String, String>> mapFactory = HashMap::new;
        // Use the overload that does not need a collection factory.
        Map<String, String> result = cfg.getValues("app.settings", keyConverter, valueConverter, mapFactory);
        Map<String, String> expected = new HashMap<>();
        expected.put("db.url", "jdbc:h2:mem:test");
        expected.put("db.user", "sa");
        assertEquals(expected, result);
    }
}
