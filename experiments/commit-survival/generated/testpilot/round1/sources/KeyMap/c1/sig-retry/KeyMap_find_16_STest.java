package io.smallrye.config;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.Assert.*;

public class KeyMap_find_16_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map manually (KeyMap stores sub‑maps as values)
        KeyMap<String> root = new KeyMap<>();

        // a.b.c = "valueC"
        // a.b.d = "valueD"
        // a.x   = "valueX"
        // z     = "valueZ"
        KeyMap<String> a = new KeyMap<>();
        KeyMap<String> b = new KeyMap<>();
        b.put("c", "valueC");
        b.put("d", "valueD");
        a.put("b", b);
        a.put("x", "valueX");
        root.put("a", a);
        root.put("z", "valueZ");

        // Find the sub‑map for the path ["a","b"]
        KeyMap<String> sub = root.find(Arrays.asList("a", "b"));
        assertNotNull("Sub‑map should not be null", sub);
        // The sub‑map must contain only the entries that are under the prefix a.b
        assertEquals("Sub‑map should contain exactly two entries", 2, sub.size());
        assertEquals("valueC", sub.get("c"));
        assertEquals("valueD", sub.get("d"));
        // Keys that are not under the prefix must not be present
        assertNull("Key \"x\" should not be present in the sub‑map", sub.get("x"));
        assertNull("Key \"z\" should not be present in the sub‑map", sub.get("z"));

        // An empty path should return the original map (or an equivalent view)
        KeyMap<String> whole = root.find(Collections.emptyList());
        assertNotNull("Result for empty path should not be null", whole);
        assertEquals("Result for empty path should be the whole map", root.size(), whole.size());
        assertEquals("valueZ", whole.get("z"));
    }
}
