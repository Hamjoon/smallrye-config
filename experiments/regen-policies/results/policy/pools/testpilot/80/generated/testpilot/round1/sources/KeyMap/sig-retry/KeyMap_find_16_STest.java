package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#find(Iterable)}.
 */
public class KeyMap_find_16_STest {

    @Test
    public void testFind() {
        // Create a KeyMap and populate it with a hierarchical key
        KeyMap<String> root = new KeyMap<>();

        // key: a.b.c -> "value"
        // The KeyMap API expects a dot‑separated string for insertion.
        root.put("a.b.c", "value");

        // 1. Find an existing intermediate node ("a")
        KeyMap<String> levelA = root.find(Arrays.asList("a"));
        assertNotNull("Existing node 'a' should be found", levelA);
        // The sub‑map should contain the remainder of the path ("b","c")
        assertEquals("value", levelA.get(Arrays.asList("b", "c")));

        // 2. Find a deeper existing node ("a","b")
        KeyMap<String> levelAB = root.find(Arrays.asList("a", "b"));
        assertNotNull("Existing node 'a.b' should be found", levelAB);
        assertEquals("value", levelAB.get(Collections.singletonList("c")));

        // 3. Find the exact leaf node ("a","b","c") – should return a map that holds the value directly
        KeyMap<String> leaf = root.find(Arrays.asList("a", "b", "c"));
        assertNotNull("Leaf node should be found", leaf);
        // The leaf map should return the value when queried with an empty iterable
        assertEquals("value", leaf.get(Collections.emptyList()));

        // 4. Attempt to find a non‑existent path – should return null
        KeyMap<String> missing = root.find(Arrays.asList("x", "y"));
        assertNull("Non‑existent path should return null", missing);
    }
}
