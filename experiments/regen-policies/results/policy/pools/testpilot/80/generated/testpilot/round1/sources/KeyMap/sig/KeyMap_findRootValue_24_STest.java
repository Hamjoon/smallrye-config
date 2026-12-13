package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_STest {

    @Test
    public void testFindRootValue() {
        // Build a KeyMap with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "rootFoo");
        map.put("foo.bar", "fooBar");
        map.put("a.b", "abValue");

        // The root value for a path is the value stored for the first segment of that path
        assertEquals("rootFoo", map.findRootValue("foo"));
        assertEquals("rootFoo", map.findRootValue("foo.bar"));
        assertEquals("rootFoo", map.findRootValue("foo.bar.baz"));
        assertEquals("abValue", map.findRootValue("a.b.c"));

        // When the first segment does not exist, the method should return null
        assertNull(map.findRootValue("unknown.path"));
    }
}
