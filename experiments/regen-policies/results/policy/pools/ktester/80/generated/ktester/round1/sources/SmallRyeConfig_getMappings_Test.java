package io.smallrye.config;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Map;
import org.eclipse.microprofile.config.inject.ConfigProperties;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import java.lang.reflect.Field;
import java.util.Collections;
import java.util.HashMap;
import java.util.concurrent.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;

@ExtendWith(MockitoExtension.class)
class SmallRyeConfig_getMappings_Test {

    /**
     * A simple configuration mapping used for the test.
     *
     * The class is annotated with {@code @ConfigProperties} so that the
     * {@link SmallRyeConfigBuilder#withMapping(Class, String)} method recognises it
     * as a mapping definition.
     */
    @ConfigProperties(prefix = "my")
    static class MyConfig {
        // No methods are required for the test – the presence of the annotation and the class type is sufficient.
    }

    /**
     * Uses reflection to set the private final {@code mappings} field of a
     * {@link SmallRyeConfig} instance.
     */
    private static void setMappingsField(SmallRyeConfig config, Map<Class<?>, Map<String, ConfigMappingObject>> value) throws Exception {
        Field f = SmallRyeConfig.class.getDeclaredField("mappings");
        f.setAccessible(true);
        f.set(config, value);
    }

    /**
     * Retrieves the private {@code mappings} field value via reflection.
     */
    private static Map<Class<?>, Map<String, ConfigMappingObject>> getMappingsField(SmallRyeConfig config) throws Exception {
        Field f = SmallRyeConfig.class.getDeclaredField("mappings");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<Class<?>, Map<String, ConfigMappingObject>> map = (Map<Class<?>, Map<String, ConfigMappingObject>>) f.get(config);
        return map;
    }

    private static Stream<Arguments> emptyAndReferenceEqualityProvider() {
        return Stream.of(arguments("Empty map after default build", (Runnable) () -> {
            SmallRyeConfig config = new SmallRyeConfigBuilder().build();
            assertTrue(config.getMappings().isEmpty(), "Default configuration must have an empty mappings map");
        }), arguments("Reference equality with internal field", (Runnable) () -> {
            try {
                SmallRyeConfig config = new SmallRyeConfigBuilder().build();
                Map<Class<?>, Map<String, ConfigMappingObject>> internal = getMappingsField(config);
                assertSame(internal, config.getMappings(), "getMappings() should return the exact internal map instance");
            } catch (Exception e) {
                fail(e);
            }
        }));
    }

    /**
     * Verify that a freshly built configuration without any explicit mappings
     * returns an empty mappings map.
     */
    @Test
    void getMappingsWhenNoMappingsDefined() {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings, "Mappings map must never be null");
        assertTrue(mappings.isEmpty(), "Mappings map should be empty when no mappings are defined");
    }

    /**
     * Verify that a configuration built with a mapping contains the expected
     * entry in the internal mappings structure.
     */
    @Test
    void getMappingsWhenMappingIsDefined() {
        // Build a configuration that registers a mapping for {@code MyConfig}
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder().withMapping(MyConfig.class, "my");
        SmallRyeConfig config = builder.build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings, "Mappings map must never be null");
        assertTrue(mappings.containsKey(MyConfig.class), "Mappings should contain an entry for the mapping class MyConfig");
        Map<String, ConfigMappingObject> inner = mappings.get(MyConfig.class);
        assertNotNull(inner, "Inner map for MyConfig must not be null");
        assertTrue(inner.containsKey("my"), "Inner map should contain the prefix 'my' for MyConfig");
        assertNotNull(inner.get("my"), "ConfigMappingObject for prefix 'my' should not be null");
    }

    @Test
    void getMappingsReturnsExactInternalInstance() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Obtain the internal field via reflection.
        Map<Class<?>, Map<String, ConfigMappingObject>> internal = getMappingsField(config);
        Map<Class<?>, Map<String, ConfigMappingObject>> viaMethod = config.getMappings();
        assertSame(internal, viaMethod, "getMappings() must return the exact internal map instance");
    }

    @Test
    void getMappingsReflectivelyInjectedSingleEntry() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Prepare a simple mapping.
        ConfigMappingObject mockObj = org.mockito.Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("my.prefix", mockObj);
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(MyConfig.class, inner);
        // Inject it.
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertNotNull(mappings);
        assertEquals(1, mappings.size());
        assertTrue(mappings.containsKey(MyConfig.class));
        assertTrue(mappings.get(MyConfig.class).containsKey("my.prefix"));
        assertSame(mockObj, mappings.get(MyConfig.class).get("my.prefix"));
    }

    @Test
    void getMappingsReturnedMapIsMutable() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Start with an empty mutable map.
        setMappingsField(config, new HashMap<>());
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = config.getMappings();
        outer.put(String.class, new HashMap<>());
        // Retrieve again – the change must be visible.
        Map<Class<?>, Map<String, ConfigMappingObject>> again = config.getMappings();
        assertTrue(again.containsKey(String.class), "Outer map must reflect mutation performed on the returned instance");
    }

    @Test
    void getMappingsWhenInternalFieldIsNull() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Force the private field to null.
        setMappingsField(config, null);
        assertNull(config.getMappings(), "When the internal field is null, getMappings() should return null");
    }

    @Test
    void getMappingsMultipleClassKeys() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        ConfigMappingObject mock1 = org.mockito.Mockito.mock(ConfigMappingObject.class);
        ConfigMappingObject mock2 = org.mockito.Mockito.mock(ConfigMappingObject.class);
        ConfigMappingObject mock3 = org.mockito.Mockito.mock(ConfigMappingObject.class);
        Map<String, ConfigMappingObject> inner1 = new HashMap<>();
        inner1.put("s1", mock1);
        Map<String, ConfigMappingObject> inner2 = new HashMap<>();
        inner2.put("i1", mock2);
        Map<String, ConfigMappingObject> inner3 = new HashMap<>();
        inner3.put("c1", mock3);
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(String.class, inner1);
        outer.put(Integer.class, inner2);
        outer.put(MyConfig.class, inner3);
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertEquals(3, mappings.size());
        assertTrue(mappings.containsKey(String.class));
        assertTrue(mappings.containsKey(Integer.class));
        assertTrue(mappings.containsKey(MyConfig.class));
        // Verify inner maps are present and mutable.
        Map<String, ConfigMappingObject> inner = mappings.get(String.class);
        inner.put("newKey", org.mockito.Mockito.mock(ConfigMappingObject.class));
        assertTrue(mappings.get(String.class).containsKey("newKey"));
    }

    @Test
    void getMappingsOuterMapIsUnmodifiable() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> mutableOuter = new HashMap<>();
        mutableOuter.put(String.class, new HashMap<>());
        Map<Class<?>, Map<String, ConfigMappingObject>> unmodifiableOuter = Collections.unmodifiableMap(mutableOuter);
        setMappingsField(config, unmodifiableOuter);
        Map<Class<?>, Map<String, ConfigMappingObject>> returned = config.getMappings();
        assertThrows(UnsupportedOperationException.class, () -> returned.put(Integer.class, new HashMap<>()));
    }

    @Test
    void getMappingsInnerMapIsUnmodifiable() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, ConfigMappingObject> mutableInner = new HashMap<>();
        mutableInner.put("k", org.mockito.Mockito.mock(ConfigMappingObject.class));
        Map<String, ConfigMappingObject> unmodifiableInner = Collections.unmodifiableMap(mutableInner);
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        outer.put(String.class, unmodifiableInner);
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> returnedOuter = config.getMappings();
        Map<String, ConfigMappingObject> returnedInner = returnedOuter.get(String.class);
        assertThrows(UnsupportedOperationException.class, () -> returnedInner.put("new", org.mockito.Mockito.mock(ConfigMappingObject.class)));
    }

    @Test
    void getMappingsConcurrentReadWrite() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        // Use a ConcurrentHashMap as the internal storage.
        ConcurrentHashMap<Class<?>, Map<String, ConfigMappingObject>> concurrentOuter = new ConcurrentHashMap<>();
        setMappingsField(config, concurrentOuter);
        int writerThreads = 5;
        int entriesPerThread = 20;
        ExecutorService exec = Executors.newFixedThreadPool(writerThreads + 2);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(writerThreads);
        // Writer tasks – each adds its own entry to the inner map without overwriting previous ones.
        for (int i = 0; i < writerThreads; i++) {
            final int idx = i;
            exec.submit(() -> {
                try {
                    startLatch.await();
                    // Choose a key (String.class or Integer.class) – we will merge entries.
                    Class<?> key = (idx % 2 == 0) ? String.class : Integer.class;
                    // Ensure an inner map exists and then put a new entry.
                    concurrentOuter.computeIfAbsent(key, k -> new ConcurrentHashMap<>()).put("k" + idx, org.mockito.Mockito.mock(ConfigMappingObject.class));
                } catch (InterruptedException ignored) {
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Reader task – repeatedly reads the map while writers are active.
        Future<?> reader = exec.submit(() -> {
            try {
                startLatch.await();
                while (doneLatch.getCount() > 0) {
                    Map<Class<?>, Map<String, ConfigMappingObject>> snapshot = config.getMappings();
                    // No ConcurrentModificationException should ever be thrown.
                    assertNotNull(snapshot);
                }
            } catch (InterruptedException ignored) {
            }
        });
        // Start everything.
        startLatch.countDown();
        // wait for writers
        doneLatch.await();
        // ensure reader completed without exception
        reader.get();
        exec.shutdownNow();
        // Verify that all expected entries are present.
        Map<Class<?>, Map<String, ConfigMappingObject>> finalMap = config.getMappings();
        // Because each writer added a distinct entry, we expect at least writerThreads entries in total.
        int totalInnerEntries = finalMap.values().stream().mapToInt(Map::size).sum();
        assertTrue(totalInnerEntries >= writerThreads, "All concurrently added entries should be present (found " + totalInnerEntries + ")");
    }

    @Test
    void getMappingsContainsNullClassKey() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<String, ConfigMappingObject> inner = new HashMap<>();
        inner.put("valid", org.mockito.Mockito.mock(ConfigMappingObject.class));
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        // null key is allowed in HashMap
        outer.put(null, inner);
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertTrue(mappings.containsKey(null), "Mappings should contain the explicit null Class key");
        assertEquals(inner, mappings.get(null));
    }

    @Test
    void getMappingsContainsNullInnerMap() throws Exception {
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();
        Map<Class<?>, Map<String, ConfigMappingObject>> outer = new HashMap<>();
        // null inner map
        outer.put(String.class, null);
        setMappingsField(config, outer);
        Map<Class<?>, Map<String, ConfigMappingObject>> mappings = config.getMappings();
        assertTrue(mappings.containsKey(String.class), "Outer map must contain the String.class key");
        assertNull(mappings.get(String.class), "Inner map for String.class should be null as injected");
    }

    @ParameterizedTest(name = "{index} => description={0}")
    @MethodSource("emptyAndReferenceEqualityProvider")
    void emptyAndReferenceEqualityTests(String description, Runnable testLogic) {
        testLogic.run();
    }
}
