package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Populate the map with a root key and a nested key
        map.put("root", "rootValue");
        map.put("root.nested", "nestedValue");
        map.put("another", "anotherValue");

        // The root key should be reported as having a root value
        assertTrue("Expected root key to have a root value", map.hasRootValue("root"));

        // A nested key that is not a root should return false
        assertFalse("Expected nested key not to have a root value", map.hasRootValue("root.nested"));

        // A key that exists only as a leaf (no sub‑keys) should also be reported as having a root value
        assertTrue("Expected leaf key to have a root value", map.hasRootValue("another"));

        // A completely unknown key should return false
        assertFalse("Expected unknown key not to have a root value", map.hasRootValue("missing"));
    }
}
