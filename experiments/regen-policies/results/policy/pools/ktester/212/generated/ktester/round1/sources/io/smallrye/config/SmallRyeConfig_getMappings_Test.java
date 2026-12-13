package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.TreeMap;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import java.util.Set;
// import org.eclipse.microprofile.config.inject.ConfigMapping;

// import org.eclipse.microprofile.config.inject.ConfigMapping;
@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMappings_Test {

    /**
     * Builder used for each test – created in {@link #setupBeforeEach()}
     */
    private SmallRyeConfigBuilder builder;

    /**
     * The {@link SmallRyeConfig} instance under test
     */
    private SmallRyeConfig config;

    /**
     * A very small config‑mapping used only for the purpose of the default tests.
     * The mapping is identified by its class object ( {@code TestMapping.class} )
     * and the prefix {@code "my"}.
     */
    @ConfigMapping(prefix = "my")
    interface TestMapping {

        String name();

        int age();
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a builder with a source that provides the properties required by TestMapping
        builder = new SmallRyeConfigBuilder().withSources(// my.name=John
        // my.age=30
        config("my.name", "John"), config("my.age", "30")).// Register the mapping class – this is what buildMappings() will process
        withMapping(TestMapping.class);
        // Build the configuration instance; the constructor already calls buildMappings()
        config = builder.build();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help the GC – not strictly necessary but mirrors the template
        builder = null;
        config = null;
    }

    /**
     * Creates a {@link SmallRyeConfig} instance using the builder (which creates a
     * default config) and then injects {@code initialMappings} into the private
     * {@code mappings} field via reflection.
     *
     * @param initialMappings the map to be set as the internal mappings
     * @return a {@link SmallRyeConfig} whose {@code getMappings()} returns the supplied map
     */
    private SmallRyeConfig createConfigWithMappings(Map<Class<?>, Map<String, Object>> initialMappings) throws Exception {
        // Build a config instance with an empty source – the actual content does not matter
        SmallRyeConfig cfg = new SmallRyeConfigBuilder().build();
        // Use reflection to replace the final field
        Field field = SmallRyeConfig.class.getDeclaredField("mappings");
        field.setAccessible(true);
        field.set(cfg, initialMappings);
        return cfg;
    }

    /**
     * Helper that creates a minimal {@link ConfigSource} exposing a single key/value pair.
     */
    private static ConfigSource config(String key, String value) {
        return new ConfigSource() {

            @Override
            public Map<String, String> getProperties() {
                return Collections.singletonMap(key, value);
            }

            @Override
            public String getValue(String propertyName) {
                return key.equals(propertyName) ? value : null;
            }

            @Override
            public String getName() {
                return "test-config-source-" + key;
            }

            @Override
            public int getOrdinal() {
                // a relatively high ordinal so it overrides defaults
                return 500;
            }

            @Override
            public Set<String> getPropertyNames() {
                // The single key this source provides
                return Collections.singleton(key);
            }
        };
    }

    /**
     * Verifies that {@link SmallRyeConfig#getMappings()} returns a map that
     * contains an entry for the mapping class that was registered with the builder.
     */
    @Test
    void getMappings_containsRegisteredMapping() {
        Map<Class<?>, Map<String, Object>> mappings = config.getMappings();
        // The outer map must contain the TestMapping class as a key
        assertTrue(mappings.containsKey(TestMapping.class), "Mappings should contain the TestMapping class");
        // The inner map should contain the two properties defined by the mapping
        Map<String, Object> inner = mappings.get(TestMapping.class);
        assertNotNull(inner, "Inner map for TestMapping must not be null");
        assertEquals(2, inner.size(), "Inner map should contain exactly two entries");
        assertTrue(inner.containsKey("name"), "Inner map must contain the 'name' key");
        assertTrue(inner.containsKey("age"), "Inner map must contain the 'age' key");
        assertEquals("John", inner.get("name"));
        assertEquals(30, inner.get("age"));
    }

    /**
     * Demonstrates that the map returned by {@code getMappings()} is mutable and
     * directly reflects changes on the configuration instance.
     */
    @Test
    void getMappings_isMutable() {
        Map<Class<?>, Map<String, Object>> mappings = config.getMappings();
        // Remove the mapping entry
        Map<String, Object> removed = mappings.remove(TestMapping.class);
        assertNotNull(removed, "Removed inner map should not be null");
        // The configuration should now report that the mapping is absent
        assertFalse(config.getMappings().containsKey(TestMapping.class), "Mappings should no longer contain TestMapping after removal");
        // Adding it back should make it visible again
        mappings.put(TestMapping.class, removed);
        assertTrue(config.getMappings().containsKey(TestMapping.class), "Mappings should contain TestMapping after re‑adding");
    }

    /**
     * Ensures that calling {@code getMappings()} does not trigger any side‑effects
     * such as additional building of mappings. The map returned must be the same
     * instance that was created in the constructor.
     */
    @Test
    void getMappings_returnsSameInstanceOnRepeatedCalls() {
        Map<Class<?>, Map<String, Object>> firstCall = config.getMappings();
        Map<Class<?>, Map<String, Object>> secondCall = config.getMappings();
        assertSame(firstCall, secondCall, "Repeated calls to getMappings() must return the same map instance");
    }

    /**
     * Empty mappings – the exact empty map supplied must be returned.
     */
    @Test
    void emptyMappings_returnsExactEmptyMap() throws Exception {
        Map<Class<?>, Map<String, Object>> empty = Collections.emptyMap();
        SmallRyeConfig cfg = createConfigWithMappings(empty);
        Map<Class<?>, Map<String, Object>> result = cfg.getMappings();
        assertSame(empty, result, "The empty map instance should be returned unchanged");
        assertEquals(0, result.size(), "Size must be zero");
    }

    /**
     * Non‑empty mappings – verify that all entries are preserved.
     */
    @Test
    void nonEmptyMappings_preservesAllEntries() throws Exception {
        Map<Class<?>, Map<String, Object>> supplied = Map.of(String.class, Map.of("key", "value"), Integer.class, Map.of("intKey", 42));
        SmallRyeConfig cfg = createConfigWithMappings(supplied);
        Map<Class<?>, Map<String, Object>> result = cfg.getMappings();
        assertEquals("value", result.get(String.class).get("key"));
        assertEquals(42, result.get(Integer.class).get("intKey"));
        assertEquals(2, result.size(), "Outer map should contain exactly two class keys");
    }

    /**
     * Reference semantics – mutating the returned map must affect the internal state.
     */
    @Test
    void referenceSemantics_mutabilityReflectedInternally() throws Exception {
        Map<Class<?>, Map<String, Object>> mutable = new HashMap<>();
        SmallRyeConfig cfg = createConfigWithMappings(mutable);
        // Mutate via the accessor
        cfg.getMappings().put(String.class, Map.of("k", "v"));
        // The internal map should now contain the entry
        assertTrue(mutable.containsKey(String.class), "Internal map should reflect the mutation");
        assertEquals(Map.of("k", "v"), mutable.get(String.class));
    }

    /**
     * Null mappings – the accessor should simply return null without throwing.
     */
    @Test
    void nullMappings_returnsNullWithoutException() throws Exception {
        SmallRyeConfig cfg = createConfigWithMappings(null);
        assertNull(cfg.getMappings(), "getMappings() should return null when the internal field is null");
    }

    /**
     * Unmodifiable initial mappings – the same instance must be returned and remain unmodifiable.
     */
    @Test
    void unmodifiableInitialMappings_preservesUnmodifiableNature() throws Exception {
        Map<Class<?>, Map<String, Object>> inner = new HashMap<>(Map.of(String.class, Map.of("k", "v")));
        Map<Class<?>, Map<String, Object>> unmodifiable = Collections.unmodifiableMap(inner);
        SmallRyeConfig cfg = createConfigWithMappings(unmodifiable);
        Map<Class<?>, Map<String, Object>> result = cfg.getMappings();
        assertSame(unmodifiable, result, "The unmodifiable map instance should be returned unchanged");
        assertThrows(UnsupportedOperationException.class, () -> result.put(Integer.class, Map.of()), "Attempting to modify the returned map must throw UnsupportedOperationException");
    }

    /**
     * Nested map mutability – inner maps must be mutable through the accessor.
     */
    @Test
    void nestedMapMutability_innerMapChangesReflected() throws Exception {
        Map<String, Object> innerMap = new HashMap<>(Map.of("innerKey", "innerValue"));
        Map<Class<?>, Map<String, Object>> outer = new HashMap<>();
        outer.put(String.class, innerMap);
        SmallRyeConfig cfg = createConfigWithMappings(outer);
        // Add a new entry to the inner map via the accessor
        cfg.getMappings().get(String.class).put("newKey", "newValue");
        assertTrue(innerMap.containsKey("newKey"), "Modification of the inner map should be visible");
        assertEquals("newValue", cfg.getMappings().get(String.class).get("newKey"));
    }

    /**
     * Map containing a null class key – should be tolerated and returned as‑is.
     */
    @Test
    void mapContainingNullClassKey_isHandledGracefully() throws Exception {
        Map<Class<?>, Map<String, Object>> map = new HashMap<>();
        map.put(null, Map.of("any", "value"));
        SmallRyeConfig cfg = createConfigWithMappings(map);
        Map<Class<?>, Map<String, Object>> result = cfg.getMappings();
        assertTrue(result.containsKey(null), "The map should contain a null class key");
        assertEquals("value", result.get(null).get("any"));
    }

    /**
     * Map containing a null inner map value – accessor should return null for that entry.
     */
    @Test
    void mapContainingNullInnerMapValue_returnsNullForThatClass() throws Exception {
        Map<Class<?>, Map<String, Object>> map = new HashMap<>();
        map.put(String.class, null);
        SmallRyeConfig cfg = createConfigWithMappings(map);
        assertNull(cfg.getMappings().get(String.class), "Inner map value should be null");
    }

    /**
     * Identity preservation – the exact same instance supplied must be returned.
     */
    @Test
    void identityPreservation_returnsExactInstance() throws Exception {
        Map<Class<?>, Map<String, Object>> treeMap = new TreeMap<>();
        treeMap.put(Integer.class, Map.of("i", 1));
        treeMap.put(Long.class, Map.of("l", 2L));
        SmallRyeConfig cfg = createConfigWithMappings(treeMap);
        assertSame(treeMap, cfg.getMappings(), "The same map instance must be returned");
    }

    /**
     * Different concrete map implementations – ordering and concrete types must be preserved.
     */
    @Test
    void concreteMapImplementations_preserveOrderingAndTypes() throws Exception {
        LinkedHashMap<String, Object> inner1 = new LinkedHashMap<>(Map.of("a", "b"));
        HashMap<String, Object> inner2 = new HashMap<>(Map.of("pi", 3.14));
        LinkedHashMap<Class<?>, Map<String, Object>> outer = new LinkedHashMap<>();
        outer.put(String.class, inner1);
        outer.put(Double.class, inner2);
        SmallRyeConfig cfg = createConfigWithMappings(outer);
        Map<Class<?>, Map<String, Object>> result = cfg.getMappings();
        // Verify ordering of the outer map (LinkedHashMap preserves insertion order)
        List<Class<?>> keys = result.keySet().stream().toList();
        assertEquals(List.of(String.class, Double.class), keys, "Outer map ordering must match insertion order");
        // Verify concrete inner map types
        assertTrue(result.get(String.class) instanceof LinkedHashMap, "Inner map for String.class should be a LinkedHashMap");
        assertTrue(result.get(Double.class) instanceof HashMap, "Inner map for Double.class should be a HashMap");
    }
}