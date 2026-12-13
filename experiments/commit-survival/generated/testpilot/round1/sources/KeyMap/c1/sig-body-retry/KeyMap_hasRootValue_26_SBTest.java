package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap that stores String values
        KeyMap<String> map = new KeyMap<>();

        // Populate the map using the correct API for storing values.
        // KeyMap stores sub‑maps, so values are added with putValue().
        map.putValue("root", "rootValue");
        map.putValue("parent.child", "childValue");

        // 1. The map contains a direct value for "root"
        assertTrue("Expected hasRootValue to be true for existing root key 'root'",
                map.hasRootValue("root"));

        // 2. The map does NOT contain a direct value for "parent" (only a sub‑key)
        assertFalse("Expected hasRootValue to be false for key 'parent' that only has sub‑keys",
                map.hasRootValue("parent"));

        // 3. The map contains a direct value for the full nested key "parent.child"
        assertTrue("Expected hasRootValue to be true for existing key 'parent.child'",
                map.hasRootValue("parent.child"));

        // 4. The map does not contain any entry for a completely unknown key
        assertFalse("Expected hasRootValue to be false for unknown key 'nonexistent'",
                map.hasRootValue("nonexistent"));
    }
}
