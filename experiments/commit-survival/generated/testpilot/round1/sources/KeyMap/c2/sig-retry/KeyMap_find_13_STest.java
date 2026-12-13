package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Build a root KeyMap with a few hierarchical keys
        KeyMap<String> root = new KeyMap<>();
        root.putValue("a.b.c", "cVal");
        root.putValue("a.b.d", "dVal");
        root.putValue("a.e", "eVal");
        root.putValue("x", "xVal");

        // Find the sub‑map that corresponds to the prefix "a.b"
        KeyMap<String> subMap = root.find("a.b");

        // Verify that the sub‑map is not null and contains exactly the expected entries
        assertNotNull("find should return a non‑null sub‑map for existing prefix", subMap);
        assertEquals("sub‑map should contain exactly two entries", 2, subMap.size());
        assertEquals("cVal", subMap.get("c"));
        assertEquals("dVal", subMap.get("d"));

        // Verify that a non‑existing prefix returns null (or an empty map)
        KeyMap<String> missing = root.find("non.existing");
        assertTrue("find should return null or an empty map for a missing prefix",
                missing == null || missing.isEmpty());
    }
}
