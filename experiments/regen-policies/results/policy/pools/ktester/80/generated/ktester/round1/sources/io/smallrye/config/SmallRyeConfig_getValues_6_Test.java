package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.function.IntFunction;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.Duration;
import org.eclipse.microprofile.config.spi.ConfigSource;
import java.util.*;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getValues_6_Test {

    static class MyCustomKey {
        // No converter registered
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} containing a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            private final Map<String, String> props = Collections.singletonMap(key, value);

            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            @Override
            public String getValue(String propertyName) {
                return props.get(propertyName);
            }

            @Override
            public String getName() {
                return "TestConfigSource-" + key;
            }

            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };
    }

    /**
     * Verify that a map of collections is correctly built from indexed properties.
     * The configuration source provides two keys, each with a comma‑separated list of integers.
     */
    @Test
    void getValues_mapOfCollections() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("my.map.key1", "1,2,3"), config("my.map.key2", "4,5")).build();
        IntFunction<ArrayList<Integer>> factory = size -> new ArrayList<>(size);
        Map<String, ArrayList<Integer>> result = cfg.getValues("my.map", String.class, Integer.class, factory);
        assertNotNull(result);
        assertEquals(2, result.size());
        assertEquals(List.of(1, 2, 3), result.get("key1"));
        assertEquals(List.of(4, 5), result.get("key2"));
    }

    /**
     * When the requested prefix does not exist, the method should return an empty map.
     */
    @Test
    void getValues_missingPrefixReturnsEmptyMap() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        IntFunction<ArrayList<String>> collectionFactory = size -> new ArrayList<>(size);
        Map<String, ArrayList<String>> result = config.getValues("non.existing.prefix", String.class, String.class, collectionFactory);
        assertNotNull(result, "Resulting map must not be null");
        assertTrue(result.isEmpty(), "Map should be empty when no matching properties are present");
    }

    // ----------------------------------------------------------------------
    @Test
    void getValues_normalMapConversion() {
        // Single integer value per key
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.example.com", "9090"), config("servers.localhost", "8080")).build();
        Map<String, List<Integer>> result = cfg.getValues("servers", String.class, Integer.class, ArrayList::new);
        assertEquals(2, result.size());
        assertEquals(List.of(9090), result.get("example.com"));
        assertEquals(List.of(8080), result.get("localhost"));
    }

    @Test
    void getValues_multipleValuesSameKey_withSetFactory() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("db.main", "jdbc:h2,jdbc:mysql")).build();
        Map<String, Set<String>> result = cfg.getValues("db", String.class, String.class, LinkedHashSet::new);
        assertEquals(1, result.size());
        assertEquals(new LinkedHashSet<>(List.of("jdbc:h2", "jdbc:mysql")), result.get("main"));
    }

    @Test
    void getValues_emptyMapWhenPropertyMissing() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.other", "value")).build();
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("emptyMap", String.class, String.class, factory));
    }

    @Test
    void getValues_numericKeys() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("ports.8080", "http"), config("ports.8443", "https")).build();
        Map<Integer, List<String>> result = cfg.getValues("ports", Integer.class, String.class, ArrayList::new);
        assertEquals(2, result.size());
        assertEquals(List.of("http"), result.get(8080));
        assertEquals(List.of("https"), result.get(8443));
    }

    @Test
    void getValues_sortedSetFactory() {
        // Each entry is a single integer value (comma‑separated list of length 1)
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.example.com", "9090"), config("servers.localhost", "8080")).build();
        IntFunction<SortedSet<Integer>> treeSetFactory = size -> new TreeSet<>();
        Map<String, SortedSet<Integer>> result = cfg.getValues("servers", String.class, Integer.class, treeSetFactory);
        assertEquals(2, result.size());
        assertEquals(Set.of(9090), result.get("example.com"));
        assertEquals(Set.of(8080), result.get("localhost"));
        List<String> keys = new ArrayList<>(result.keySet());
        assertEquals(List.of("example.com", "localhost"), keys);
    }

    @Test
    void getValues_booleanKeys() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("flags.true", "on"), config("flags.false", "off")).build();
        Map<Boolean, List<String>> result = cfg.getValues("flags", Boolean.class, String.class, ArrayList::new);
        assertEquals(2, result.size());
        assertEquals(List.of("on"), result.get(true));
        assertEquals(List.of("off"), result.get(false));
    }

    @Test
    void getValues_durationValues() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("timeouts.read", "PT10S")).build();
        Map<String, List<Duration>> result = cfg.getValues("timeouts", String.class, Duration.class, ArrayList::new);
        assertEquals(1, result.size());
        assertEquals(List.of(Duration.ofSeconds(10)), result.get("read"));
    }

    @Test
    void getValues_propertyExistsButNotIndexed() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().withSources(config("simple", "value")).build();
        Map<String, List<String>> result = config.getValues("simple", String.class, String.class, ArrayList::new);
        assertTrue(result.isEmpty(), "Non‑indexed property should yield an empty map");
    }

    // ----------------------------------------------------------------------
    @Test
    void getValues_nullPropertyNameThrowsNPE() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(NullPointerException.class, () -> config.getValues(null, String.class, Integer.class, ArrayList::new));
    }

    @Test
    void getValues_emptyPropertyNameThrowsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("", String.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_whitespacePropertyNameThrowsIllegalArgumentException() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        assertThrows(IllegalArgumentException.class, () -> config.getValues("   ", String.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_nullCollectionFactoryThrowsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.myhost", "8080")).build();
        assertThrows(NullPointerException.class, () -> cfg.getValues("servers", String.class, Integer.class, null));
    }

    @Test
    void getValues_invalidKeyConversionThrowsConfigException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("invalidKey.host", "8080")).build();
        assertThrows(RuntimeException.class, () -> cfg.getValues("invalidKey", Integer.class, Integer.class, ArrayList::new));
    }

    @Test
    void getValues_invalidValueConversionThrowsConfigException() {
        // “yes” cannot be converted to Boolean – use a value that is definitely invalid for Integer
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("invalidValue.true", "not-an-int")).build();
        assertThrows(RuntimeException.class, () -> cfg.getValues("invalidValue", Boolean.class, Integer.class, ArrayList::new));
    }

    @Test
    void getValues_missingConverterForKeyThrowsIllegalArgumentException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("customType.some", "value")).build();
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("customType", MyCustomKey.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_primitiveKeyTypeThrowsIllegalArgumentException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.myhost", "8080")).build();
        // Primitive key types are not allowed – the method should reject them.
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("servers", int.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_primitiveValueTypeThrowsIllegalArgumentException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("flags.true", "true")).build();
        // Primitive value types are not allowed.
        assertThrows(IllegalArgumentException.class, () -> cfg.getValues("flags", String.class, boolean.class, ArrayList::new));
    }

    @Test
    void getValues_collectionFactoryReturnsNullThrowsNPE() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.myhost", "8080")).build();
        IntFunction<ArrayList<Integer>> nullFactory = size -> null;
        assertThrows(NullPointerException.class, () -> cfg.getValues("servers", String.class, Integer.class, nullFactory));
    }

    @Test
    void getValues_immutableCollectionFactoryThrowsUnsupportedOperationException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("servers.myhost", "8080")).build();
        IntFunction<List<Integer>> immutableFactory = size -> Collections.emptyList();
        assertThrows(UnsupportedOperationException.class, () -> cfg.getValues("servers", String.class, Integer.class, immutableFactory));
    }

    @Test
    void getValues_collectionFactoryThrowsRuntimeExceptionIsPropagated() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("factoryFails.key", "value")).build();
        IntFunction<ArrayList<String>> explodingFactory = i -> {
            throw new RuntimeException("factory fail");
        };
        RuntimeException ex = assertThrows(RuntimeException.class, () -> cfg.getValues("factoryFails", String.class, String.class, explodingFactory));
        assertEquals("factory fail", ex.getMessage());
    }

    @Test
    void getValues_missingPrefixThrowsNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("some.other.prop", "value")).build();
        IntFunction<ArrayList<String>> factory = size -> new ArrayList<>(size);
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("non.existing.prefix", String.class, String.class, factory));
    }

    @Test
    void getValues_propertyExistsButNotIndexedThrowsNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().withSources(config("simple", "value")).build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("simple", String.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_nullPropertyNameThrowsNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues(null, String.class, Integer.class, ArrayList::new));
    }

    @Test
    void getValues_emptyPropertyNameThrowsNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("", String.class, String.class, ArrayList::new));
    }

    @Test
    void getValues_whitespacePropertyNameThrowsNoSuchElementException() {
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        assertThrows(NoSuchElementException.class, () -> cfg.getValues("   ", String.class, String.class, ArrayList::new));
    }
}
