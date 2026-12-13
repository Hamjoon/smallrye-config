package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.*;

public class KeyMap_find_16_STest {

    @Test
    public void testFind() {
        // Build a hierarchical map
        KeyMap<String> root = new KeyMap<>();

        // Populate the map with a few entries using the String‑based API
        root.put("a.b", "valueAB");
        root.put("a.c", "valueAC");
        root.put("x", "valueX");

        // 1. Find an existing subtree ("a")
        KeyMap<String> subMap = root.find(Arrays.asList("a"));
        assertNotNull("Sub‑map for path ['a'] should not be null", subMap);
        // The sub‑map should expose the remaining parts of the original keys
        assertEquals("valueAB", subMap.get("b"));
        assertEquals("valueAC", subMap.get("c"));

        // 2. Find a leaf node – should return a map that contains the leaf value
        KeyMap<String> leafMap = root.find(Arrays.asList("x"));
        assertNotNull("Leaf map for path ['x'] should not be null", leafMap);
        // The leaf map itself represents the value; calling get with an empty key returns it
        assertEquals("valueX", leafMap.get(""));

        // 3. Find a non‑existent path – should return null
        KeyMap<String> missing = root.find(Arrays.asList("non", "existent"));
        assertNull("Finding a non‑existent path should return null", missing);

        // 4. Find with an empty iterable – should return the original map (root)
        KeyMap<String> rootAgain = root.find(Arrays.asList());
        assertSame("Finding with an empty iterable should return the original map", root, rootAgain);
    }
}
