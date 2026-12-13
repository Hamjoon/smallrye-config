package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_getOrCreateAny_Test {

    private KeyMap<String> map;

    @BeforeEach
    void setupBeforeEach() {
        // Each test gets a fresh, empty KeyMap instance
        map = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        map = null;
    }

    /**
     * Utility method that uses reflection to read the private {@code any} field.
     * This is only used to assert the internal state before the first call to
     * {@code getOrCreateAny()}. The production code never relies on reflection.
     */
    private static KeyMap<String> getPrivateAnyField(KeyMap<String> map) {
        try {
            Field field = KeyMap.class.getDeclaredField("any");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            KeyMap<String> any = (KeyMap<String>) field.get(map);
            return any;
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access private field 'any' via reflection", e);
        }
    }

    /**
     * Writes an arbitrary value into the private {@code any} field via reflection.
     *
     * @param map   the KeyMap instance whose field should be modified
     * @param value the value to set (may be null or of an incompatible type)
     */
    private static void setPrivateAnyField(KeyMap<?> map, Object value) {
        try {
            Field field = KeyMap.class.getDeclaredField("any");
            field.setAccessible(true);
            field.set(map, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to set private field 'any' via reflection", e);
        }
    }

    @Test
    void getOrCreateAnyCreatesNewInstanceWhenAbsent() {
        // The 'any' field is initially null
        assertNull(getPrivateAnyField(map));
        // First call should create a new KeyMap and store it
        KeyMap<String> any1 = map.getOrCreateAny();
        assertNotNull(any1, "getOrCreateAny should never return null");
        assertSame(any1, map.getAny(), "The created instance must be stored in the map's any field");
        // The private 'any' field should now be non‑null
        assertNotNull(getPrivateAnyField(map));
    }

    @Test
    void getOrCreateAnyReturnsExistingInstance() {
        // Create the any instance once
        KeyMap<String> first = map.getOrCreateAny();
        // Subsequent calls must return the exact same object
        KeyMap<String> second = map.getOrCreateAny();
        assertSame(first, second, "Subsequent calls must return the same any instance");
    }

    @Test
    void anyInstanceBehavesLikeRegularKeyMap() {
        // Obtain the any map and put a root value into it
        KeyMap<String> any = map.getOrCreateAny();
        any.putRootValue("anyRoot");
        // The value should be reachable through the any map itself
        assertEquals("anyRoot", any.getRootValue());
        // And also reachable via the public getAny() accessor on the original map
        assertEquals("anyRoot", map.getAny().getRootValue());
    }

    @Test
    void getOrCreateAnyDoesNotAffectOtherEntries() {
        // Add a regular child entry before creating the any map
        map.findOrAdd("regular").putRootValue("regularValue");
        // Create the any map
        KeyMap<String> any = map.getOrCreateAny();
        any.putRootValue("anyValue");
        // Verify both structures are independent
        assertEquals("regularValue", map.findRootValue("regular"));
        assertEquals("anyValue", map.getAny().getRootValue());
    }

    @Test
    void anyFieldAlreadySetReturnsSameInstance() {
        // Manually set the 'any' field using the public API
        KeyMap<String> preSet = new KeyMap<>();
        // should store 'preSet' as the any map
        map.putAny(preSet);
        // Verify that getOrCreateAny does not create a new instance
        KeyMap<String> result = map.getOrCreateAny();
        assertSame(preSet, result, "When 'any' is already set, the same instance must be returned");
    }

    @Test
    void anyMapIsDistinctFromParentMap() {
        KeyMap<String> any = map.getOrCreateAny();
        assertNotSame(map, any, "The any map must be a different object from its parent");
    }

    @Test
    void entriesPreservedAfterMultipleCalls() {
        // Create any map and add two child entries
        KeyMap<String> any = map.getOrCreateAny();
        any.put("first", new KeyMap<>());
        any.put("second", new KeyMap<>());
        // Call getOrCreateAny again and verify the same instance and entries
        KeyMap<String> anyAgain = map.getOrCreateAny();
        assertSame(any, anyAgain, "Subsequent calls must return the same any instance");
        assertEquals(2, anyAgain.size(), "The any map should retain previously added entries");
        assertTrue(anyAgain.containsKey("first"));
        assertTrue(anyAgain.containsKey("second"));
    }

    @Test
    void modificationsPersistAcrossMultipleCalls() {
        // Obtain the any map and modify it
        KeyMap<String> any = map.getOrCreateAny();
        any.findOrAdd("child").putRootValue("childValue");
        // Call getOrCreateAny several times
        for (int i = 0; i < 3; i++) {
            KeyMap<String> returned = map.getOrCreateAny();
            assertSame(any, returned, "Each call must return the same any instance");
            // The modification must still be visible
            assertEquals("childValue", returned.findRootValue("child"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = { "Integer", "String" })
    void genericTypeIndependence(String type) {
        // Verify that the method works for different generic parameters
        if ("Integer".equals(type)) {
            KeyMap<Integer> intMap = new KeyMap<>();
            KeyMap<Integer> any = intMap.getOrCreateAny();
            assertNotNull(any, "Any map for Integer should not be null");
        } else {
            KeyMap<String> strMap = new KeyMap<>();
            KeyMap<String> any = strMap.getOrCreateAny();
            assertNotNull(any, "Any map for String should not be null");
        }
    }

    @Test
    void nullAnyAfterPutAnyCreatesNewInstance() throws Exception {
        // First create a valid any map
        KeyMap<String> first = map.getOrCreateAny();
        assertNotNull(first);
        // Explicitly reset the private 'any' field to null via the public API
        map.putAny(null);
        assertNull(getPrivateAnyField(map), "The any field should be null after putAny(null)");
        // A subsequent call must create a fresh instance
        KeyMap<String> second = map.getOrCreateAny();
        assertNotNull(second);
        assertNotSame(first, second, "A new any instance should be created after the previous one was cleared");
    }

    @Test
    void anyFieldContainsIncompatibleTypeThrowsClassCastException() throws Exception {
        // Use reflection to set the private 'any' field to an incompatible object
        setPrivateAnyField(map, new Object());
        // The next call should attempt to cast the object to KeyMap<V> and fail
        assertThrows(ClassCastException.class, () -> map.getOrCreateAny(), "When the 'any' field holds a non‑KeyMap object, getOrCreateAny must throw ClassCastException");
    }
}