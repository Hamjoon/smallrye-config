package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#find(String)}.
 */
public class KeyMap_find_12_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map
        KeyMap<String> map = new KeyMap<>();
        map.put("a.b.c", "value1");
        map.put("a.b.d", "value2");
        map.put("a.e", "value3");
        map.put("x.y", "valueX");

        // Find an existing sub‑path
        KeyMap<String> sub = map.find("a.b");
        assertNotNull("find(\"a.b\") should return a non‑null sub‑map", sub);
        // The sub‑map should contain only the leaf keys under the requested path
        assertEquals("Sub‑map should contain exactly 2 entries", 2, sub.size());
        assertEquals("value1", sub.get("c"));
        assertEquals("value2", sub.get("d"));
        // Keys that are not directly under the requested path must not appear
        assertNull("Key \"e\" should not be present in the sub‑map for \"a.b\"", sub.get("e"));
        assertNull("Key \"x\" should not be present in the sub‑map for \"a.b\"", sub.get("x"));

        // Find a top‑level path
        KeyMap<String> top = map.find("a");
        assertNotNull(top);
        assertEquals(3, top.size());
        assertEquals("value3", top.get("e"));
        // The nested keys are exposed without the prefix
        assertEquals("value1", top.get("b.c"));
        assertEquals("value2", top.get("b.d"));

        // Find a non‑existent path should return null
        assertNull("find on a non‑existent path must return null", map.find("non.existent"));
    }
}
