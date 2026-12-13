package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_find_12_SBTest {

    @Test
    public void testFind() {
        // Use a raw KeyMap to avoid generic‑type mismatches in the stub implementation
        @SuppressWarnings("unchecked")
        KeyMap map = new KeyMap();

        // Populate the map with hierarchical keys and simple String values
        map.put("a.b.c", "value1");
        map.put("a.b.d", "value2");
        map.put("a.x", "value3");
        map.put("b.y", "value4");

        // Find a sub‑map for the prefix "a.b"
        KeyMap subMap = map.find("a.b");
        assertNotNull("find should never return null for an existing prefix", subMap);
        // The sub‑map should contain only the remaining parts of the keys under "a.b"
        assertThat(subMap.keySet(), containsInAnyOrder("c", "d"));
        assertEquals("value1", subMap.get("c"));
        assertEquals("value2", subMap.get("d"));
        // The size should reflect only the entries that match the prefix
        assertEquals(2, subMap.size());

        // Find a sub‑map for a prefix that does not exist – should be empty but not null
        KeyMap emptyMap = map.find("non.existent");
        assertNotNull("find should return an empty map for a non‑existent prefix", emptyMap);
        assertTrue("The map for a non‑existent prefix should be empty", emptyMap.isEmpty());

        // Find a sub‑map for a top‑level prefix "a"
        KeyMap aMap = map.find("a");
        assertNotNull(aMap);
        // Remaining keys after stripping "a." are "b.c", "b.d", and "x"
        assertThat(aMap.keySet(), containsInAnyOrder("b.c", "b.d", "x"));
        assertEquals("value1", aMap.get("b.c"));
        assertEquals("value2", aMap.get("b.d"));
        assertEquals("value3", aMap.get("x"));
        assertEquals(3, aMap.size());
    }
}
