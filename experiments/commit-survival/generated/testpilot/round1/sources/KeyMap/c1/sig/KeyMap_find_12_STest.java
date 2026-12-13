package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map
        KeyMap<String> map = new KeyMap<>();
        map.put("a.b.c", "cValue");
        map.put("a.b.d", "dValue");
        map.put("a.e", "eValue");
        map.put("x", "xValue");

        // Find an existing sub‑tree
        KeyMap<String> sub = map.find("a.b");
        assertNotNull("Sub‑map for existing path should not be null", sub);
        assertEquals("cValue", sub.get("c"));
        assertEquals("dValue", sub.get("d"));
        // Keys that are not under the requested prefix must not be present
        assertNull("Key not under the prefix must be absent", sub.get("e"));
        assertNull("Key not under the prefix must be absent", sub.get("x"));

        // Find a non‑existing path – should return null
        KeyMap<String> missing = map.find("non.existent");
        assertNull("Sub‑map for non‑existing path should be null", missing);
    }
}
