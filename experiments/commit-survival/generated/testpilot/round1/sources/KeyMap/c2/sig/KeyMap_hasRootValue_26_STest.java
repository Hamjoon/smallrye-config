package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Populate the map with a mixture of root and nested keys
        map.put("root", "rootValue");
        map.put("root.child", "childValue");
        map.put("another", "anotherValue");
        map.put("deep.nested.key", "deepValue");

        // Positive cases – the exact key exists at the root level of the supplied path
        assertTrue("Expected root key to have a direct value", map.hasRootValue("root"));
        assertTrue("Expected nested child key to have a direct value", map.hasRootValue("root.child"));
        assertTrue("Expected another key to have a direct value", map.hasRootValue("another"));
        assertTrue("Expected deep nested key to have a direct value", map.hasRootValue("deep.nested.key"));

        // Negative cases – the supplied path does not have a direct value
        assertFalse("Expected missing key to have no direct value", map.hasRootValue("missing"));
        assertFalse("Expected deeper non‑existent path to have no direct value", map.hasRootValue("deep.nested.key.grand"));
        assertFalse("Expected parent of an existing nested key without its own value to be false", map.hasRootValue("deep.nested"));
    }
}
