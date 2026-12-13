package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_SBTest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a root entry and a deeper entry
        KeyMap<String> map = new KeyMap<>();

        // The KeyMap API stores leaf values via the `putValue` method (not the generic `put`
        // which is used for nested sub‑maps).  Using the correct method makes the test compile.
        map.putValue("foo", "rootValue");
        map.putValue("foo.bar", "deepValue");
        map.putValue("baz.qux", "otherValue");

        // The root value should be returned for a path that starts with the root key
        assertEquals("rootValue", map.findRootValue("foo"));
        assertEquals("rootValue", map.findRootValue("foo.bar"));
        assertEquals("rootValue", map.findRootValue("foo.bar.baz"));

        // When the root key is not present, the method should return null
        assertNull(map.findRootValue("nonexistent"));
        assertNull(map.findRootValue("nonexistent.subkey"));

        // A different root key should not interfere with the original root key
        assertEquals("otherValue", map.findRootValue("baz.qux"));
        assertEquals("otherValue", map.findRootValue("baz.qux.extra"));
        assertNull(map.findRootValue("baz")); // no direct root entry for "baz"
    }
}
