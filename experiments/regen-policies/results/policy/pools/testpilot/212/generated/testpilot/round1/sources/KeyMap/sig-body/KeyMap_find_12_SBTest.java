package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link KeyMap#find(String)}.
 */
public class KeyMap_find_12_SBTest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with hierarchical keys
        KeyMap<String> root = new KeyMap<>();
        root.put("a.b.c", "valueC");
        root.put("a.b.d", "valueD");
        root.put("a.e", "valueE");
        root.put("x", "valueX");

        // Find an existing sub‑map
        KeyMap<String> sub = root.find("a.b");
        assertNotNull("Sub‑map for existing path should not be null", sub);
        // The sub‑map should expose the leaf keys relative to the searched path
        assertEquals("valueC", sub.get("c"));
        assertEquals("valueD", sub.get("d"));
        // Keys that are not under the searched path must not be present
        assertNull("Key not under the searched path must be absent", sub.get("e"));
        assertNull("Unrelated key must be absent", sub.get("x"));

        // Find a deeper existing sub‑map (leaf node)
        KeyMap<String> leaf = root.find("a.b.c");
        assertNotNull("Leaf sub‑map should not be null", leaf);
        // For a leaf the map is expected to be empty (no further children)
        assertTrue("Leaf sub‑map should be empty", leaf.isEmpty());

        // Find a non‑existing path – should return null
        KeyMap<String> missing = root.find("non.existent.path");
        assertNull("Non‑existent path should return null", missing);
    }
}
