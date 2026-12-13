package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#find(NameIterator, StringBuilder)}.
 */
public class KeyMap_find_14_SBTest {

    /**
     * Scenario 1: a two‑segment path "a.b" resolves to the deepest child map.
     */
    @Test
    public void testFindDeepestChild() {
        // Build a real hierarchy using the public API.
        // The leaf value is stored under the full key "a.b".
        KeyMap<String> root = new KeyMap<>();
        root.put("a.b", "leaf-value");

        // NameIterator that yields the segments "a" and "b".
        NameIterator iterator = new NameIterator("a.b");
        StringBuilder sb = new StringBuilder();

        // Execute the method under test.
        KeyMap<String> result = root.find(iterator, sb);

        // The result must be the map that contains the leaf entry.
        assertNotNull("The find method should return a non‑null map for an existing path", result);
        // The map should contain the leaf value we stored.
        assertEquals("leaf-value", result.get("b"));
    }

    /**
     * Scenario 2: a single segment that does not exist should yield {@code null}.
     */
    @Test
    public void testFindMissingSegment() {
        // Empty map – no entries at all.
        KeyMap<String> root = new KeyMap<>();

        // NameIterator that yields a non‑existent segment.
        NameIterator iterator = new NameIterator("missing");
        StringBuilder sb = new StringBuilder();

        KeyMap<String> result = root.find(iterator, sb);
        assertNull("When the first segment is not present, find should return null", result);
    }
}
