package io.smallrye.config;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class KeyMap_removeRootValue_Test {

    private KeyMap<String> mapWithValue;

    private KeyMap<String> emptyMap;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a map that already has a root value
        mapWithValue = new KeyMap<>();
        mapWithValue.putRootValue("initial");
        // Initialise an empty map (no root value)
        emptyMap = new KeyMap<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC (not strictly necessary)
        mapWithValue = null;
        emptyMap = null;
    }

    @Test
    void removeRootValueWhenPresent() {
        // pre‑condition: the map reports having a root value
        assertTrue(mapWithValue.hasRootValue(), "Map should report a root value before removal");
        assertEquals("initial", mapWithValue.getRootValue(), "Root value should be the one we set");
        // act
        String removed = mapWithValue.removeRootValue();
        // verify the returned value
        assertEquals("initial", removed, "removeRootValue should return the previous root value");
        // post‑condition: the map no longer has a root value
        assertFalse(mapWithValue.hasRootValue(), "Map should no longer have a root value after removal");
        assertNull(mapWithValue.getRootValue(), "Root value should be null after removal");
    }

    @Test
    void removeRootValueWhenAbsent() {
        // pre‑condition: the map does not have a root value
        assertFalse(emptyMap.hasRootValue(), "Empty map should not have a root value");
        assertNull(emptyMap.getRootValue(), "Root value of an empty map should be null");
        // act
        String removed = emptyMap.removeRootValue();
        // The internal sentinel is cast to V and therefore appears as null
        assertNull(removed, "removeRootValue should return null when no root value is present");
        assertFalse(emptyMap.hasRootValue(), "Map should still report no root value");
        assertNull(emptyMap.getRootValue(), "Root value should remain null");
    }

    @Test
    void subsequentRemovalsAreIdempotent() {
        // First removal – should return the original value
        String first = mapWithValue.removeRootValue();
        assertEquals("initial", first, "First removal should return the original value");
        // Second removal – now there is no root value, so the sentinel (null) is returned
        String second = mapWithValue.removeRootValue();
        assertNull(second, "Second removal should return null as the root value has already been cleared");
    }

    @Test
    void removeRootValueWhenRootIsExplicitlyNull() {
        // Set the root value to null explicitly
        mapWithValue.putRootValue(null);
        assertTrue(mapWithValue.hasRootValue(), "Map should consider null as a stored root value");
        assertNull(mapWithValue.getRootValue(), "Root value should be null after explicit set");
        // act
        String removed = mapWithValue.removeRootValue();
        // The method should return the stored null and clear the flag
        assertNull(removed, "removeRootValue should return null when the stored root value is null");
        assertFalse(mapWithValue.hasRootValue(), "After removal, hasRootValue() must be false");
        assertNull(mapWithValue.getRootValue(), "After removal, getRootValue() must be null");
    }

    @Test
    void removeRootValueDoesNotAffectChildEntries() {
        // Add a child entry under key "child"
        KeyMap<String> child = new KeyMap<>();
        child.putRootValue("childValue");
        mapWithValue.put("child", child);
        // Ensure child is reachable before removal
        assertNotNull(mapWithValue.get("child"), "Child entry must be present before removal");
        assertEquals("childValue", mapWithValue.get("child").getRootValue(), "Child's root value should be as set before removal");
        // Remove the root value of the parent map
        String removed = mapWithValue.removeRootValue();
        assertEquals("initial", removed, "Parent root value should be returned");
        // Verify that child entry is still intact
        KeyMap<String> retrievedChild = mapWithValue.get("child");
        assertNotNull(retrievedChild, "Child entry must still be present after parent root removal");
        assertEquals("childValue", retrievedChild.getRootValue(), "Child's root value must remain unchanged after parent root removal");
        assertTrue(mapWithValue.hasRootValue() == false, "Parent should no longer have a root value");
    }
}
