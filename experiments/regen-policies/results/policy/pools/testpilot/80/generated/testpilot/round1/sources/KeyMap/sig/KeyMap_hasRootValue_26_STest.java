package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance and populate it with a mix of root and nested keys
        KeyMap<String, String> map = new KeyMap<>();
        map.put("root", "rootValue");               // direct root entry
        map.put("root.child", "childValue");        // nested entry under the same root
        map.put("another.root", "anotherValue");    // different root with a dot in its name
        map.put("leaf", "leafValue");               // another independent root entry

        // The method should report true for keys that have an explicit value at the root level
        assertTrue("Expected root key to have a root value", map.hasRootValue("root"));
        assertTrue("Expected leaf key to have a root value", map.hasRootValue("leaf"));
        assertTrue("Expected another.root key to have a root value", map.hasRootValue("another.root"));

        // It should report false for keys that only exist as a prefix of a deeper key
        assertFalse("Expected root.child not to be considered a root value for 'root'", map.hasRootValue("root.child"));
        assertFalse("Expected non‑existent key to have no root value", map.hasRootValue("nonexistent"));
        assertFalse("Expected prefix without its own value to have no root value", map.hasRootValue("another"));
    }
}
