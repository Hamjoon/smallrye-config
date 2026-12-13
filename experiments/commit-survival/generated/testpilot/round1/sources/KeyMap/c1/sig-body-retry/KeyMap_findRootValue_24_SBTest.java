package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_SBTest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a root entry and a deeper entry
        KeyMap<String> map = new KeyMap<>();
        // The KeyMap API stores leaf values via putValue, not put
        map.putValue("root", "rootValue");
        map.putValue("root.child", "childValue");
        map.putValue("other", "otherValue");

        // 1. The root value should be returned for a deeper path that shares the same root
        assertEquals("rootValue", map.findRootValue("root.child.grand"));

        // 2. When the path is exactly the root key, the same root value is returned
        assertEquals("rootValue", map.findRootValue("root"));

        // 3. If there is no entry for the root segment of the supplied path, null is returned
        assertNull(map.findRootValue("nonexistent.segment"));

        // 4. A different root entry should be returned for a path that starts with that root
        assertEquals("otherValue", map.findRootValue("other.something"));
    }
}
