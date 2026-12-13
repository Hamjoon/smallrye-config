package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Populate the map with a simple root key and a nested key
        map.put("rootKey", "rootValue");
        map.put("rootKey.nested", "nestedValue");

        // The map should report that the exact root key exists
        assertTrue("hasRootValue should return true for an existing root key",
                map.hasRootValue("rootKey"));

        // The map should also report true for a path that has a nested entry,
        // because the root part of the path is present
        assertTrue("hasRootValue should return true when a nested key shares the same root",
                map.hasRootValue("rootKey.nested"));

        // A completely unrelated key must not be reported as present
        assertFalse("hasRootValue should return false for a non‑existent key",
                map.hasRootValue("nonExistentKey"));
    }
}
