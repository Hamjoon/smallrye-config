package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link KeyMap#find(String)}.
 */
public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map using raw types to avoid generic‑type mismatches
        @SuppressWarnings("unchecked")
        KeyMap rawMap = new KeyMap();
        rawMap.put("a.b.c", "value1");
        rawMap.put("a.b.d", "value2");
        rawMap.put("a.e", "value3");
        rawMap.put("x.y", "valueX");

        // Find an existing sub‑path
        @SuppressWarnings("unchecked")
        KeyMap sub = rawMap.find("a.b");
        assertNotNull("find(\"a.b\") should return a non‑null sub‑map", sub);
        // The sub‑map should contain only the leaf keys under the requested path
        assertEquals("Sub‑map should contain exactly 2 entries", 2, sub.size());
        assertEquals("value1", (String) sub.get("c"));
        assertEquals("value2", (String) sub.get("d"));
        // Keys that are not directly under the requested path must not appear
        assertNull("Key \"e\" should not be present in the sub‑map for \"a.b\"", sub.get("e"));
        assertNull("Key \"x\" should not be present in the sub‑map for \"a.b\"", sub.get("x"));

        // Find a top‑level path
        @SuppressWarnings("unchecked")
        KeyMap top = rawMap.find("a");
        assertNotNull(top);
        assertEquals(3, top.size());
        assertEquals("value3", (String) top.get("e"));
        // The nested keys are exposed without the prefix
        assertEquals("value1", (String) top.get("b.c"));
        assertEquals("value2", (String) top.get("b.d"));

        // Find a non‑existent path should return null
        assertNull("find on a non‑existent path must return null", rawMap.find("non.existent"));
    }
}
