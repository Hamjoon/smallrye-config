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

        // Populate the map with a few entries
        List<String> pathAB = Arrays.asList("a", "b");
        List<String> pathAC = Arrays.asList("a", "c");
        List<String> pathX = Arrays.asList("x");

        root.put(pathAB, "valueAB");
        root.put(pathAC, "valueAC");
        root.put(pathX, "valueX");

        // 1. Find an existing subtree ("a")
        KeyMap<String> subMap = root.find(Arrays.asList("a"));
        assertNotNull("Sub‑map for path ['a'] should not be null", subMap);
        // The sub‑map should expose the remaining parts of the original keys
        assertEquals("valueAB", subMap.get(Arrays.asList("b")));
        assertEquals("valueAC", subMap.get(Arrays.asList("c")));

        // 2. Find a leaf node – should return a map that contains the leaf value
        KeyMap<String> leafMap = root.find(pathX);
        assertNotNull("Leaf map for path ['x'] should not be null", leafMap);
        // The leaf map itself represents the value; calling get with an empty path returns it
        assertEquals("valueX", leafMap.get(Arrays.asList()));

        // 3. Find a non‑existent path – should return null
        KeyMap<String> missing = root.find(Arrays.asList("non", "existent"));
        assertNull("Finding a non‑existent path should return null", missing);

        // 4. Find with an empty iterable – should return the original map (root)
        KeyMap<String> rootAgain = root.find(Arrays.asList());
        assertSame("Finding with an empty iterable should return the original map", root, rootAgain);
    }
}
