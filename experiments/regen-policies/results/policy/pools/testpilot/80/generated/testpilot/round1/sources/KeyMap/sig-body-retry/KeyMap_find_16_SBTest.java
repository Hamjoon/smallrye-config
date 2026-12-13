package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link KeyMap#find(Iterable)}.
 *
 * The test builds a hierarchical {@code KeyMap} using dot‑separated keys,
 * then queries a sub‑tree with {@code find(Iterable<String>)} and verifies
 * that the returned map contains exactly the expected entries.
 *
 * NOTE: The original test used the generic form {@code KeyMap<String>} which
 * does not match the signature of {@code KeyMap#put} in the current API
 * (it expects a {@code KeyMap} as the value).  To keep the test focused on
 * the behaviour of {@code find} we use the raw type of {@code KeyMap},
 * which sidesteps the generic mismatch while still exercising the same
 * logic.
 */
public class KeyMap_find_16_SBTest {

    @Test
    public void testFind() {
        // -----------------------------------------------------------------
        // 1. Build a hierarchical KeyMap
        // -----------------------------------------------------------------
        // Use the raw type to avoid generic‑type incompatibility with the
        // current KeyMap API.
        KeyMap root = new KeyMap();

        // Keys are dot‑separated; the map splits them into a tree internally.
        root.put("a.b.c", "value-c");
        root.put("a.b.d", "value-d");
        root.put("a.x",   "value-x");
        root.put("b",     "value-b");

        // -----------------------------------------------------------------
        // 2. Locate the sub‑map for the path ["a","b"]
        // -----------------------------------------------------------------
        List<String> path = Arrays.asList("a", "b");
        KeyMap sub = root.find(path);

        // The sub‑map must not be null and must contain the two entries that
        // continue after the prefix "a.b".
        assertNotNull("find should return a non‑null sub‑map for an existing path", sub);
        assertEquals("value-c", sub.get("c"));
        assertEquals("value-d", sub.get("d"));

        // Keys that are not under the requested prefix must be absent.
        assertNull("Key 'x' is not under prefix a.b, therefore it must be absent", sub.get("x"));
        assertNull("Key 'b' (top‑level) is not under prefix a.b, therefore it must be absent", sub.get("b"));

        // -----------------------------------------------------------------
        // 3. Verify that the original map is unchanged
        // -----------------------------------------------------------------
        assertEquals("value-c", root.get("a.b.c"));
        assertEquals("value-d", root.get("a.b.d"));
        assertEquals("value-x", root.get("a.x"));
        assertEquals("value-b", root.get("b"));

        // -----------------------------------------------------------------
        // 4. Query a non‑existent path – the contract of KeyMap#find is to
        //    return an empty map (never null).  Verify that behaviour.
        // -----------------------------------------------------------------
        List<String> missingPath = Arrays.asList("non", "existent");
        KeyMap empty = root.find(missingPath);
        assertNotNull("find must never return null, even for a missing path", empty);
        assertTrue("The map for a missing path must be empty", empty.isEmpty());
    }
}
