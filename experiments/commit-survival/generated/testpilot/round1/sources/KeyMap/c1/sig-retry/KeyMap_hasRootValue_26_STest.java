package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Populate the map with a nested key and a simple leaf key
        map.put("root.nested", "nestedValue");
        map.put("another", "anotherValue");

        // The root key does NOT have a direct (root) value because it only serves as a namespace
        assertFalse("Expected root key NOT to have a root value", map.hasRootValue("root"));

        // A nested key that is a leaf should return true
        assertTrue("Expected nested leaf key to have a root value", map.hasRootValue("root.nested"));

        // A key that exists only as a leaf (no sub‑keys) should be reported as having a root value
        assertTrue("Expected leaf key to have a root value", map.hasRootValue("another"));

        // A completely unknown key should return false
        assertFalse("Expected unknown key not to have a root value", map.hasRootValue("missing"));
    }
}
