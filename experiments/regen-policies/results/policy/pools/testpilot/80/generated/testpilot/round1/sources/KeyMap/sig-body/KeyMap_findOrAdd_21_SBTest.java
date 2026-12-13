package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 */
public class KeyMap_findOrAdd_21_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First lookup – should create a new sub‑map for the path ["a","b"]
        KeyMap<Object> first = root.findOrAdd(Arrays.asList("a", "b"));
        assertNotNull("findOrAdd should never return null", first);
        assertTrue("Newly created sub‑map should be empty", first.isEmpty());

        // Second lookup with the same path – should return the exact same instance
        KeyMap<Object> second = root.findOrAdd(Arrays.asList("a", "b"));
        assertSame("Repeated findOrAdd with identical path must return the same instance", first, second);

        // A different path must yield a different sub‑map
        KeyMap<Object> different = root.findOrAdd(Arrays.asList("a", "c"));
        assertNotSame("Different path must produce a different sub‑map", first, different);
        assertTrue("Newly created different sub‑map should also be empty", different.isEmpty());

        // Verify that the root map now contains the intermediate keys
        // The root should contain a mapping for "a" that itself is a KeyMap
        Object aNode = root.get("a");
        assertNotNull("Root should contain an entry for the first segment 'a'", aNode);
        assertTrue("Entry for 'a' should be a KeyMap", aNode instanceof KeyMap);

        // The sub‑map for ["a","b"] should be reachable via the intermediate map
        @SuppressWarnings("unchecked")
        KeyMap<Object> aMap = (KeyMap<Object>) aNode;
        assertSame("The sub‑map reachable via the intermediate map must be the same as returned earlier",
                first, aMap.findOrAdd(Collections.singletonList("b")));
    }
}
