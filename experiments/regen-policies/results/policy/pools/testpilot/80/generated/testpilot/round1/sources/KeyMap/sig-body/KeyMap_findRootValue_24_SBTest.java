package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_SBTest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a root key and a nested key
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "rootValue");
        map.put("foo.bar", "nestedValue");
        map.put("baz.qux", "anotherValue");

        // The root value for a nested path should be the value stored under the first segment
        assertEquals("rootValue", map.findRootValue("foo.bar"));
        assertEquals("rootValue", map.findRootValue("foo.bar.baz"));

        // When the path itself is a root key, the same value should be returned
        assertEquals("rootValue", map.findRootValue("foo"));

        // If there is no root entry for the first segment, the method should return null
        assertNull(map.findRootValue("unknown.segment"));
        assertNull(map.findRootValue("baz.qux.quux")); // "baz" has no root entry, only "baz.qux"
    }
}
