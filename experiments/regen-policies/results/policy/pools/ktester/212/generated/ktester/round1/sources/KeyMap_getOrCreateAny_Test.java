package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;

@ExtendWith(MockitoExtension.class)
class KeyMap_getOrCreateAny_Test {

    private KeyMap<String> emptyMap;

    private KeyMap<String> sourceMap;

    @BeforeEach
    void setupBeforeEach() {
        emptyMap = new KeyMap<>();
        sourceMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        emptyMap = null;
        sourceMap = null;
    }

    @Test
    void getOrCreateAnyCreatesWhenAbsent() {
        // The 'any' child should be created lazily
        KeyMap<String> any = emptyMap.getOrCreateAny();
        assertNotNull(any, "getOrCreateAny should never return null");
        // The newly created any node should not have a root value yet
        assertNull(any.getRootValue(), "Newly created any node should have null root value");
        // The same instance should be reachable via the public getter
        assertSame(any, emptyMap.getAny(), "getAny() must return the same instance created by getOrCreateAny()");
    }

    @Test
    void getOrCreateAnyReturnsExistingInstance() {
        KeyMap<String> first = emptyMap.getOrCreateAny();
        KeyMap<String> second = emptyMap.getOrCreateAny();
        assertSame(first, second, "Subsequent calls must return the same any instance");
    }

    @Test
    void putAllCopiesAnyRootValue() {
        // Prepare a source map that already contains an 'any' node with a root value
        sourceMap.getOrCreateAny().putRootValue("anyRoot");
        // Perform the merge
        emptyMap.putAll(sourceMap);
        // After putAll, the target map must have an 'any' node
        KeyMap<String> anyInTarget = emptyMap.getAny();
        assertNotNull(anyInTarget, "Target map should contain an any node after putAll");
        // The root value of the any node must be copied from the source
        assertEquals("anyRoot", anyInTarget.getRootValue(), "Root value of the any node must be transferred by putAll");
    }

    @Test
    void putAllDoesNotCreateAnyWhenSourceHasNone() {
        // Source map has no 'any' node
        emptyMap.putAll(sourceMap);
        assertNull(emptyMap.getAny(), "Target map should not create an any node when source has none");
    }

    @Test
    void getOrCreateAnyReusesExistingAnySetViaPutAny() {
        // Manually set the internal any field using the public API
        KeyMap<String> manualAny = new KeyMap<>();
        emptyMap.putAny(manualAny);
        // getOrCreateAny must return the same instance without creating a new one
        KeyMap<String> result = emptyMap.getOrCreateAny();
        assertSame(manualAny, result, "getOrCreateAny should return the manually set any map");
    }

    @Test
    void getOrCreateAnyMutationVisibility() {
        // Obtain the any map and mutate it
        KeyMap<String> any = emptyMap.getOrCreateAny();
        KeyMap<String> child = new KeyMap<>();
        any.put("child", child);
        // Subsequent call must return the same map containing the mutation
        KeyMap<String> anyAgain = emptyMap.getOrCreateAny();
        assertSame(any, anyAgain, "Subsequent call must return the same any instance");
        assertTrue(anyAgain.containsKey("child"), "Mutations on the any map must be visible on later calls");
        assertSame(child, anyAgain.get("child"), "Stored child map should be the same instance");
    }

    @Test
    void putAnyIfAbsentWhenAbsent() {
        // The map has no any node initially
        KeyMap<String> newAny = new KeyMap<>();
        KeyMap<String> returned = emptyMap.putAnyIfAbsent(newAny);
        // putAnyIfAbsent should store and return the supplied instance
        assertSame(newAny, returned, "putAnyIfAbsent must return the supplied map when absent");
        assertSame(newAny, emptyMap.getAny(), "The supplied map must become the internal any");
        // getOrCreateAny must now return the same instance (no lazy creation)
        assertSame(newAny, emptyMap.getOrCreateAny(), "Lazy creation path must be bypassed when any is already present");
    }

    @Test
    void putAnyIfAbsentWhenPresent() {
        // Create an any node via lazy creation
        KeyMap<String> firstAny = emptyMap.getOrCreateAny();
        // Attempt to replace it with a new instance
        KeyMap<String> secondAny = new KeyMap<>();
        KeyMap<String> returned = emptyMap.putAnyIfAbsent(secondAny);
        // The original any must stay unchanged
        assertSame(firstAny, returned, "putAnyIfAbsent must return the original any when already present");
        assertSame(firstAny, emptyMap.getAny(), "Original any must remain stored");
        // Subsequent lazy call must still return the first instance
        assertSame(firstAny, emptyMap.getOrCreateAny(), "Existing any must not be overwritten by putAnyIfAbsent");
    }

    @Test
    void anyMapIsIndependentFromRegularEntries() {
        // Add a regular child entry
        emptyMap.put("regular", new KeyMap<>());
        int sizeBefore = emptyMap.size();
        // Access the any map – it should not affect the key set or size
        emptyMap.getOrCreateAny();
        assertEquals(sizeBefore, emptyMap.size(), "size() must remain unchanged after getOrCreateAny()");
        assertTrue(emptyMap.keySet().contains("regular"), "Regular entry must still be present in keySet()");
        assertFalse(emptyMap.keySet().contains("any"), "The any map must not appear as a regular key");
    }

    @Test
    void nestedAnyInitiallyNull() throws Exception {
        // Obtain the top‑level any map
        KeyMap<String> topAny = emptyMap.getOrCreateAny();
        // Verify that the nested any field of this map is null
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        Object nestedAny = anyField.get(topAny);
        assertNull(nestedAny, "A freshly created any map must have its internal any field null");
        // Calling getOrCreateAny on the nested map should create a new any map
        KeyMap<String> nestedCreated = topAny.getOrCreateAny();
        assertNotNull(nestedCreated, "Calling getOrCreateAny on the nested map must create a new any map");
        // Ensure that the newly created nested any map is distinct from the top level any
        assertNotSame(topAny, nestedCreated, "Nested any map must be a different instance");
    }
}
