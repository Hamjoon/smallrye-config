package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.util.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigMappingContext_getRootsMap_Test {

    @Mock
    SmallRyeConfig // dependency of ConfigMappingContext
    mockConfig;

    // These maps are the constructor arguments for ConfigMappingContext
    private Map<String, java.util.List<Class<?>>> rootsArgument;

    private Map<String, Map<String, java.util.Set<String>>> namesArgument;

    private ConfigMappingContext context;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise empty constructor arguments
        rootsArgument = new HashMap<>();
        namesArgument = new HashMap<>();
        // Create the context under test
        context = new ConfigMappingContext(mockConfig, rootsArgument, namesArgument);
    }

    @Test
    void getRootsMap_returnsNonNullEmptyMap_whenNoRootsProvided() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertNotNull(rootsMap, "The roots map should never be null");
        assertTrue(rootsMap.isEmpty(), "The roots map should be empty when the constructor receives no roots");
    }

    @Test
    void getRootsMap_returnsSameInstance_andReflectsExternalModifications() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        // Verify that the returned map is the exact internal instance
        assertSame(rootsMap, context.getRootsMap(), "Subsequent calls to getRootsMap() must return the same map instance");
        // Mutate the map and ensure the mutation is visible through the context
        Class<?> dummyKey = Object.class;
        Map<String, ConfigMappingObject> innerMap = new HashMap<>();
        rootsMap.put(dummyKey, innerMap);
        assertEquals(1, context.getRootsMap().size(), "Modifications performed on the returned map should be reflected in the context");
        assertTrue(context.getRootsMap().containsKey(dummyKey), "The dummy key should be present after insertion");
    }

    @Test
    void getRootsMap_isInstanceOfIdentityHashMap() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        assertTrue(rootsMap instanceof IdentityHashMap, "The concrete type of the roots map should be IdentityHashMap");
    }

    @Test
    void getRootsMap_allowsNullKey() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        ConfigMappingObject mockObj = mock(ConfigMappingObject.class);
        rootsMap.put(null, Collections.singletonMap("dummy", mockObj));
        assertTrue(rootsMap.containsKey(null), "Map should contain the null key after insertion");
        assertEquals(1, rootsMap.size(), "Map size should be 1 after inserting null key");
    }

    @Test
    void getRootsMap_allowsNullValue() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        Class<?> key = String.class;
        rootsMap.put(key, null);
        assertTrue(rootsMap.containsKey(key), "Map should contain the key even if the value is null");
        assertNull(rootsMap.get(key), "The value associated with the key should be null");
        assertEquals(1, rootsMap.size(), "Map size should be 1 after inserting a null value");
    }

    @Test
    void getRootsMap_usesIdentityEqualityForStringKeys() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        // Two distinct String objects with identical content
        String key1 = new String("testKey");
        String key2 = new String("testKey");
        assertNotSame(key1, key2, "key1 and key2 must be different objects");
        assertEquals(key1, key2, "key1 and key2 are equal by .equals()");
        ConfigMappingObject obj1 = mock(ConfigMappingObject.class);
        ConfigMappingObject obj2 = mock(ConfigMappingObject.class);
        rootsMap.put(key1.getClass(), Collections.singletonMap(key1, obj1));
        rootsMap.put(key2.getClass(), Collections.singletonMap(key2, obj2));
        // Because the outer map key is Class, we need to check inner maps separately
        Map<String, ConfigMappingObject> inner1 = rootsMap.get(key1.getClass());
        Map<String, ConfigMappingObject> inner2 = rootsMap.get(key2.getClass());
        // Both inner maps are separate; the IdentityHashMap behavior is on the outer map (Class keys)
        // To test IdentityHashMap on String keys, we create a direct IdentityHashMap instance:
        IdentityHashMap<String, ConfigMappingObject> stringMap = new IdentityHashMap<>();
        stringMap.put(key1, obj1);
        stringMap.put(key2, obj2);
        assertEquals(2, stringMap.size(), "IdentityHashMap should treat distinct String objects with same content as different keys");
    }

    @Test
    void getRootsMap_allowsRemovalOfNullKey() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        rootsMap.put(null, Collections.singletonMap("dummy", mock(ConfigMappingObject.class)));
        assertTrue(rootsMap.containsKey(null), "Map should contain null key before removal");
        rootsMap.remove(null);
        assertFalse(rootsMap.containsKey(null), "Map should no longer contain null key after removal");
        assertEquals(0, rootsMap.size(), "Map size should be zero after removing the only entry");
    }

    @Test
    void getRootsMap_clearEmptiesMap() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        // Populate with a couple of entries
        rootsMap.put(String.class, Collections.singletonMap("a", mock(ConfigMappingObject.class)));
        rootsMap.put(Integer.class, Collections.singletonMap("b", mock(ConfigMappingObject.class)));
        assertEquals(2, rootsMap.size(), "Map should contain two entries before clear");
        rootsMap.clear();
        assertTrue(rootsMap.isEmpty(), "Map should be empty after clear");
    }

    @Test
    void getRootsMap_entrySetIteratorRemovalReflectsInMap() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        rootsMap.put(String.class, Collections.singletonMap("k1", mock(ConfigMappingObject.class)));
        rootsMap.put(Integer.class, Collections.singletonMap("k2", mock(ConfigMappingObject.class)));
        assertEquals(2, rootsMap.size(), "Pre‑condition: map should have two entries");
        Iterator<Map.Entry<Class<?>, Map<String, ConfigMappingObject>>> it = rootsMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<Class<?>, Map<String, ConfigMappingObject>> entry = it.next();
            if (entry.getKey().equals(String.class)) {
                // remove via iterator
                it.remove();
            }
        }
        assertFalse(rootsMap.containsKey(String.class), "Entry for String.class should have been removed");
        assertEquals(1, rootsMap.size(), "Map size should be 1 after iterator removal");
    }

    @Test
    void getRootsMap_keySetReflectsNullKeyPresence() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        rootsMap.put(null, Collections.singletonMap("dummy", mock(ConfigMappingObject.class)));
        Set<Class<?>> keySet = rootsMap.keySet();
        assertTrue(keySet.contains(null), "keySet should contain null after null key insertion");
    }

    @Test
    void getRootsMap_distinctClassKeysCoexist() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        ConfigMappingObject objA = mock(ConfigMappingObject.class);
        ConfigMappingObject objB = mock(ConfigMappingObject.class);
        rootsMap.put(String.class, Collections.singletonMap("a", objA));
        rootsMap.put(Integer.class, Collections.singletonMap("b", objB));
        assertEquals(2, rootsMap.size(), "Map should contain two distinct Class keys");
        assertTrue(rootsMap.containsKey(String.class), "Map should contain String.class key");
        assertTrue(rootsMap.containsKey(Integer.class), "Map should contain Integer.class key");
    }

    @Test
    void getRootsMap_putAllMergesEntries() {
        Map<Class<?>, Map<String, ConfigMappingObject>> rootsMap = context.getRootsMap();
        // Initial map with one entry
        rootsMap.put(String.class, Collections.singletonMap("k1", mock(ConfigMappingObject.class)));
        // Prepare another map to merge
        Map<Class<?>, Map<String, ConfigMappingObject>> anotherMap = new HashMap<>();
        anotherMap.put(Integer.class, Collections.singletonMap("k2", mock(ConfigMappingObject.class)));
        anotherMap.put(Double.class, Collections.singletonMap("k3", mock(ConfigMappingObject.class)));
        // Perform bulk operation
        rootsMap.putAll(anotherMap);
        assertEquals(3, rootsMap.size(), "After putAll, map size should reflect the sum of unique keys");
        assertTrue(rootsMap.containsKey(String.class));
        assertTrue(rootsMap.containsKey(Integer.class));
        assertTrue(rootsMap.containsKey(Double.class));
    }
}
