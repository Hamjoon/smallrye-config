package io.smallrye.config;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class KeyMap_getAny_Test {

    private KeyMap<String> root;

    private KeyMap<String> anyMap;

    private KeyMap<String> anyMap1;

    private KeyMap<String> anyMap2;

    @BeforeEach
    void setupBeforeEach() {
        root = new KeyMap<>();
        anyMap = new KeyMap<>();
        anyMap1 = new KeyMap<>();
        anyMap2 = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC; not strictly required
        root = null;
        anyMap = null;
        anyMap1 = null;
        anyMap2 = null;
    }

    @Test
    void getAnyReturnsNullWhenNotSet() {
        assertNull(root.getAny(), "getAny() should return null when no any‑map has been associated");
    }

    @Test
    void getOrCreateAnyCreatesAndReturnsMap() {
        KeyMap<String> created = root.getOrCreateAny();
        assertNotNull(created, "getOrCreateAny() must create a non‑null any‑map");
        assertSame(created, root.getAny(), "Subsequent getAny() should return the same instance created by getOrCreateAny()");
    }

    @Test
    void putAnyAssignsProvidedMap() {
        // Assign a custom any‑map
        root.putAny(anyMap);
        assertSame(anyMap, root.getAny(), "putAny() should store the supplied map and getAny() must return it");
    }

    @Test
    void putAnyIfAbsentDoesNotOverwriteExistingAny() {
        // First set an any‑map
        root.putAny(anyMap);
        KeyMap<String> anotherAny = new KeyMap<>();
        // Attempt to replace it with putAnyIfAbsent
        root.putAnyIfAbsent(anotherAny);
        // The original map must remain
        assertSame(anyMap, root.getAny(), "putAnyIfAbsent() must not replace an existing any‑map");
    }

    @Test
    void putAnyIfAbsentSetsWhenNonePresent() {
        // No any‑map initially
        assertNull(root.getAny(), "Pre‑condition: any‑map should be null");
        // Use putAnyIfAbsent
        root.putAnyIfAbsent(anyMap);
        assertSame(anyMap, root.getAny(), "putAnyIfAbsent() should set the any‑map when it was previously null");
    }

    @Test
    void anyMapBehavesLikeRegularKeyMap() {
        // Create an any‑map via getOrCreateAny and add a child
        KeyMap<String> any = root.getOrCreateAny();
        any.findOrAdd("child").putRootValue("value");
        // The child should be reachable through the root's any‑map
        assertEquals("value", root.getAny().findRootValue("child"));
    }

    @Test
    void putAnyNullResetsAny() {
        // Set a non‑null any‑map first
        root.putAny(anyMap);
        assertNotNull(root.getAny(), "Pre‑condition: any‑map should be set");
        // Reset by passing null
        root.putAny(null);
        assertNull(root.getAny(), "putAny(null) must clear the any‑map, resulting in getAny() returning null");
    }

    @Test
    void putAnyIfAbsentNullDoesNotCreateAny() {
        // Attempt to set a null any‑map via putAnyIfAbsent
        root.putAnyIfAbsent(null);
        assertNull(root.getAny(), "putAnyIfAbsent(null) must leave the any‑field unset; getAny() should return null");
    }

    @Test
    void putAnyIfAbsentThenPutAnyOverwrites() {
        // First add via putAnyIfAbsent
        root.putAnyIfAbsent(anyMap1);
        assertSame(anyMap1, root.getAny(), "Any‑map should be the one added by putAnyIfAbsent");
        // Overwrite with putAny
        root.putAny(anyMap2);
        assertSame(anyMap2, root.getAny(), "putAny(anyMap2) must replace the previously stored any‑map");
    }

    @Test
    void putAnyThenPutAnyIfAbsentDoesNotOverwrite() {
        // First add via putAny
        root.putAny(anyMap1);
        assertSame(anyMap1, root.getAny(), "Any‑map should be the one added by putAny");
        // Attempt to replace with putAnyIfAbsent
        root.putAnyIfAbsent(anyMap2);
        assertSame(anyMap1, root.getAny(), "putAnyIfAbsent must NOT replace an existing any‑map set by putAny");
    }

    @Test
    void multiplePutAnyIfAbsentKeepsFirstNonNull() {
        // First call with a non‑null map
        root.putAnyIfAbsent(anyMap1);
        // Second call with a different non‑null map
        root.putAnyIfAbsent(anyMap2);
        assertSame(anyMap1, root.getAny(), "The first non‑null any‑map supplied to putAnyIfAbsent must be retained");
    }

    @Test
    void putAnyIfAbsentThenPutAnyNullClearsAny() {
        // Set via putAnyIfAbsent
        root.putAnyIfAbsent(anyMap1);
        assertNotNull(root.getAny(), "Pre‑condition: any‑map should be set");
        // Clear using putAny(null)
        root.putAny(null);
        assertNull(root.getAny(), "After putAny(null) the any‑field must be reset to null");
    }

    @Test
    void putAnyIfAbsentAfterClearCreatesNewAny() {
        // Set and then clear
        root.putAnyIfAbsent(anyMap1);
        root.putAny(null);
        assertNull(root.getAny(), "Pre‑condition: any‑map should be cleared");
        // Add a new any‑map after the clear
        root.putAnyIfAbsent(anyMap2);
        assertSame(anyMap2, root.getAny(), "After clearing, putAnyIfAbsent should store the new any‑map");
    }
}
