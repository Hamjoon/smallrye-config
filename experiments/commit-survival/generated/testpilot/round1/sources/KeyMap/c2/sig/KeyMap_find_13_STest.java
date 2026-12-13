package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Build a root KeyMap with a few hierarchical keys
        KeyMap<String> root = new KeyMap<>();
        root.put("a.b.c", "cVal");
        root.put("a.b.d", "dVal");
        root.put("a.e", "eVal");
        root.put("x", "xVal");

        // Create a NameIterator that points to the prefix "a.b"
        KeyMap.NameIterator iterator = new KeyMap.NameIterator("a.b");

        // Find the sub‑map that corresponds to the prefix "a.b"
        KeyMap<String> subMap = root.find(iterator);

        // Verify that the sub‑map is not null and contains exactly the expected entries
        assertNotNull("find should return a non‑null sub‑map for existing prefix", subMap);
        assertEquals("sub‑map should contain exactly two entries", 2, subMap.size());
        assertEquals("cVal", subMap.get("c"));
        assertEquals("dVal", subMap.get("d"));

        // Verify that a non‑existing prefix returns null
        KeyMap.NameIterator missingIter = new KeyMap.NameIterator("non.existing");
        assertNull("find should return null for a missing prefix", root.find(missingIter));
    }
}
