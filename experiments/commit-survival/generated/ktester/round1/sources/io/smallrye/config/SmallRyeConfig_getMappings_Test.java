package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.DisplayName;
import org.mockito.Mockito;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMappings_Test {

    // Minimal classes used as map keys in the tests
    static final class SampleClass {
    }

    static final class AnotherClass {
    }

    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "my")
    interface MyMapping {

        // A single property – the actual value is irrelevant for the mapping‑presence test
        String value();
    }

    /**
     * Sets the private {@code mappings} field of the given {@link SmallRyeConfig}
     * instance via reflection.
     *
     * @param config the config instance whose field should be set
     * @param value  the value to assign (may be {@code null})
     */
    private static void setMappingsField(SmallRyeConfig config, Map<Class<?>, Map<String, ConfigMappingObject>> value) throws Exception {
        Field field = SmallRyeConfig.class.getDeclaredField("mappings");
        field.setAccessible(true);
        field.set(config, value);
    }

    /**
     * When a {@link SmallRyeConfig} instance is created without any explicit
     * configuration mappings, the {@code mappings} map must be non‑null and empty.
     */
    @Test
    void getMappingsIsEmptyWhenNoMappingsDefined() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings, "The mappings map should never be null");
        assertTrue(mappings.isEmpty(), "The mappings map should be empty when no mappings are defined");
    }

    /**
     * When a configuration mapping is registered via {@link SmallRyeConfigBuilder#withMapping(Class)},
     * the resulting {@code mappings} map must contain an entry for the mapping class.
     *
     * <p>The test defines a minimal {@code @ConfigMapping} interface, registers it,
     * and then checks that {@code getMappings()} contains a non‑null inner map for that
     * interface.</p>
     */
    @Test
    void getMappingsContainsRegisteredMapping() {
        // Register a simple mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder().withMapping(MyMapping.class).build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings, "The mappings map should never be null");
        assertTrue(mappings.containsKey(MyMapping.class), "The mappings map should contain an entry for the registered mapping class");
        // The inner map holds the mapping objects keyed by the prefix; it must be non‑null
        Map<String, ConfigMappingObject> inner = mappings.get(MyMapping.class);
        assertNotNull(inner, "The inner map for the registered mapping must not be null");
        // At least one entry (the root prefix) should be present
        assertFalse(inner.isEmpty(), "The inner map for the registered mapping should contain at least one entry");
    }

    /**
     * The internal {@code mappings} field is set to a new empty {@link HashMap}
     * via reflection. {@code getMappings()} should return that same empty map.
     */
    @Test
    @DisplayName("Empty mappings – returns empty map")
    void emptyMappings_returnsEmptyMap() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        setMappingsField(config, new HashMap<>());
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings, "Returned map must not be null");
        assertTrue(mappings.isEmpty(), "Returned map should be empty");
    }

    /**
     * Populate {@code mappings} with a single entry (key = {@code SampleClass.class},
     * value = inner map containing a mocked {@link ConfigMappingObject}).
     * The accessor must expose this entry.
     */
    @Test
    @DisplayName("Non‑empty mappings – single entry")
    void nonEmptyMappings_singleEntry() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigMappingObject mockObj = Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("sample", mockObj);
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(SampleClass.class, inner);
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> result = config.getMappings();
        assertEquals(1, result.size(), "Outer map should contain exactly one entry");
        assertTrue(result.containsKey(SampleClass.class), "Outer map must contain SampleClass key");
        assertSame(inner, result.get(SampleClass.class), "Inner map instance must be the one we set");
    }

    /**
     * Verify that the map returned by {@code getMappings()} is the exact same
     * instance stored in the private field (reference equality).  Mutating the
     * returned map must affect the internal state.
     */
    @Test
    @DisplayName("Reference integrity – same instance")
    void referenceIntegrity_sameInstance() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> returned = config.getMappings();
        assertSame(outer, returned, "Returned map should be the exact same instance as the field");
        // modify via the returned reference and verify the internal field sees the change
        returned.put(AnotherClass.class, Collections.emptyMap());
        assertTrue(outer.containsKey(AnotherClass.class), "Modification through returned map must be reflected internally");
    }

    /**
     * Set the private {@code mappings} field to {@code null}. The accessor does
     * not guard against null, therefore {@code getMappings()} should return null
     * without throwing.
     */
    @Test
    @DisplayName("Null handling – returns null")
    void nullHandling_returnsNull() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        setMappingsField(config, null);
        assertNull(config.getMappings(), "When the internal field is null, the accessor should return null");
    }

    /**
     * Populate {@code mappings} with two distinct class keys and verify the
     * size reflects both entries.
     */
    @Test
    @DisplayName("Multiple entries – size 2")
    void multipleEntries_sizeTwo() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(SampleClass.class, new HashMap<>());
        outer.put(AnotherClass.class, new HashMap<>());
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> result = config.getMappings();
        assertEquals(2, result.size(), "Outer map should contain two entries");
        assertTrue(result.containsKey(SampleClass.class));
        assertTrue(result.containsKey(AnotherClass.class));
    }

    /**
     * Insert an entry whose inner map is empty and verify that the accessor
     * returns the outer map with an empty inner map for the given key.
     */
    @Test
    @DisplayName("Inner map empty – size 0")
    void innerMapEmpty_returnsEmptyInnerMap() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, ConfigMappingObject> emptyInner = new HashMap<>();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(SampleClass.class, emptyInner);
        setMappingsField(config, outer);
        Map<String, ConfigMappingObject> inner = config.getMappings().get(SampleClass.class);
        assertNotNull(inner, "Inner map should not be null");
        assertTrue(inner.isEmpty(), "Inner map must be empty");
    }

    /**
     * Set the inner map value to {@code null} for a class key and verify that
     * {@code getMappings()} exposes the null value without throwing.
     */
    @Test
    @DisplayName("Inner map null value – exposed as null")
    void innerMapNullValue_exposedAsNull() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        // explicit null inner map
        outer.put(SampleClass.class, null);
        setMappingsField(config, outer);
        Map<String, ConfigMappingObject> inner = config.getMappings().get(SampleClass.class);
        assertNull(inner, "Inner map for SampleClass should be null");
    }

    /**
     * Invoke {@code getMappings()} twice and assert that both returned references
     * are identical (reference equality).
     */
    @Test
    @DisplayName("Repeated calls – same instance")
    void repeatedCalls_consistency() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> first = config.getMappings();
        Map<Class<?>, Map<String, ConfigMappingObject>> second = config.getMappings();
        assertSame(first, second, "Multiple calls must return the exact same map instance");
    }

    /**
     * Assign an unmodifiable map to the private field and verify that the accessor
     * returns that map.  Any mutating operation on the returned map must throw
     * {@link UnsupportedOperationException}.
     */
    @Test
    @DisplayName("Unmodifiable map handling – throws on modification")
    void unmodifiableMapHandling_throwsOnModification() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mutable = new HashMap<>();
        mutable.put(SampleClass.class, new HashMap<>());
        Map<Class<?>, Map<String, ConfigMappingObject>> unmodifiable = Collections.unmodifiableMap(mutable);
        setMappingsField(config, unmodifiable);
        Map<Class<?>, Map<String, ConfigMappingObject>> returned = config.getMappings();
        assertSame(unmodifiable, returned, "Returned map should be the unmodifiable instance we set");
        // Attempt to modify – must fail
        assertThrows(UnsupportedOperationException.class, () -> returned.put(AnotherClass.class, new HashMap<>()), "Modifying the unmodifiable map should throw UnsupportedOperationException");
    }

    /**
     * Use a {@link ConcurrentHashMap} as the backing map, modify it from another thread,
     * and verify that the change is visible through the reference returned by
     * {@code getMappings()}.
     */
    @Test
    @DisplayName("Concurrent map behavior – modifications visible")
    void concurrentMapBehavior_modificationsVisible() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConcurrentHashMap<Class<?>, Map<String, ConfigMappingObject>> concurrentMap = new ConcurrentHashMap<>();
        concurrentMap.put(SampleClass.class, new HashMap<>());
        setMappingsField(config, concurrentMap);
        // Latch to synchronize the background thread
        CountDownLatch latch = new CountDownLatch(1);
        Thread modifier = new Thread(() -> {
            // Add a new entry after a short pause
            try {
                Thread.sleep(50);
            } catch (InterruptedException ignored) {
            }
            concurrentMap.put(AnotherClass.class, new HashMap<>());
            latch.countDown();
        });
        modifier.start();
        // Wait for the background thread to finish its insertion
        assertTrue(latch.await(1, TimeUnit.SECONDS), "Background modification should complete");
        Map<Class<?>, Map<String, ConfigMappingObject>> result = config.getMappings();
        assertTrue(result.containsKey(AnotherClass.class), "Modification performed on the concurrent map must be visible through getMappings()");
    }
}