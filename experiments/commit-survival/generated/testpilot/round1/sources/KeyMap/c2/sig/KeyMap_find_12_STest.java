package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "baz");
        map.put("foo.qux", "quux");
        map.put("other", "value");

        // Find the sub‑map for the existing prefix "foo"
        KeyMap<String> sub = map.find("foo");
        assertNotNull("Sub‑map for existing prefix should not be null", sub);
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertEquals("baz", sub.get("bar"));
        assertEquals("quux", sub.get("qux"));

        // Find with a non‑existent prefix should return null (or an empty map depending on implementation)
        // The contract of KeyMap#find is to return null when the path cannot be resolved.
        assertNull("Sub‑map for non‑existent prefix should be null", map.find("nonexistent"));
    }
}
