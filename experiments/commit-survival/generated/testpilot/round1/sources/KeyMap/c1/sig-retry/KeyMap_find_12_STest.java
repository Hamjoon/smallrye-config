package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

@SuppressWarnings("unchecked")
public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map using the raw type to avoid generic‑type mismatches
        KeyMap rawMap = new KeyMap();
        rawMap.put("a.b.c", "cValue");
        rawMap.put("a.b.d", "dValue");
        rawMap.put("a.e", "eValue");
        rawMap.put("x", "xValue");

        // Find an existing sub‑tree
        KeyMap<String> sub = (KeyMap<String>) rawMap.find("a.b");
        assertNotNull("Sub‑map for existing path should not be null", sub);
        assertEquals("cValue", sub.get("c"));
        assertEquals("dValue", sub.get("d"));
        // Keys that are not under the requested prefix must not be present
        assertNull("Key not under the prefix must be absent", sub.get("e"));
        assertNull("Key not under the prefix must be absent", sub.get("x"));

        // Find a non‑existing path – should return null
        KeyMap<String> missing = (KeyMap<String>) rawMap.find("non.existent");
        assertNull("Sub‑map for non‑existing path should be null", missing);
    }
}
