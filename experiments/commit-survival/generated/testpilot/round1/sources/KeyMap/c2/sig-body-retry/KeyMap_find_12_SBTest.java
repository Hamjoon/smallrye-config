package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_12_SBTest {

    @Test
    public void testFind() {
        // Build a hierarchical key map
        KeyMap<String> root = new KeyMap<>();

        // Use the raw type to bypass the generic signature of put()
        @SuppressWarnings("unchecked")
        KeyMap rawRoot = (KeyMap) root;
        rawRoot.put("a.b.c", "value1");
        rawRoot.put("a.b.d", "value2");
        rawRoot.put("x", "valueX");

        // Existing path – should return a non‑null sub‑map containing the expected entries
        KeyMap<String> sub = root.find("a.b");
        assertNotNull("Sub‑map for existing path 'a.b' must not be null", sub);
        assertEquals("value1", sub.get("c"));
        assertEquals("value2", sub.get("d"));
        assertNull("Key 'x' must not be present in the sub‑map for 'a.b'", sub.get("x"));

        // Non‑existing path – should return null
        KeyMap<String> missing = root.find("non.existent");
        assertNull("Sub‑map for a non‑existent path must be null", missing);
    }
}
