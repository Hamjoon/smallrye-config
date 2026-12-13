package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Populate the map with a nested key only.
        // The presence of a nested key should make the root part of the path
        // appear as a root value in the map.
        map.put("rootKey.nested", "nestedValue");

        // The map should report that the exact root key exists because a
        // nested entry under that root is present.
        assertTrue("hasRootValue should return true for an existing root key derived from a nested entry",
                map.hasRootValue("rootKey"));

        // The map should also report true for the full nested path.
        assertTrue("hasRootValue should return true when the full nested key is present",
                map.hasRootValue("rootKey.nested"));

        // A completely unrelated key must not be reported as present.
        assertFalse("hasRootValue should return false for a non‑existent key",
                map.hasRootValue("nonExistentKey"));
    }
}
