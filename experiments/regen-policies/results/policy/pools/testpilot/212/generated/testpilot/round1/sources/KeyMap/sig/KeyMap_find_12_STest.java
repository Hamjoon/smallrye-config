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
        // Build a hierarchical key map
        KeyMap<String> root = new KeyMap<>();
        root.put("a.b.c", "value1");
        root.put("a.b.d", "value2");
        root.put("x", "value3");

        // Existing prefix – should return a sub‑map containing the remaining keys
        KeyMap<String> sub = root.find("a.b");
        assertThat("Sub‑map for existing prefix must not be null", sub, Matchers.notNullValue());
        assertEquals("value1", sub.get("c"));
        assertEquals("value2", sub.get("d"));
        // Keys that are not under the prefix must be absent
        assertNull("Key not under the prefix must be absent", sub.get("x"));

        // Deeper lookup – the sub‑map itself can be queried further
        KeyMap<String> leaf = sub.find("c");
        assertThat("Leaf map for existing leaf must not be null", leaf, Matchers.notNullValue());
        assertEquals("value1", leaf.get("")); // the leaf map stores the value under an empty key

        // Non‑existing prefix – should return null
        assertNull("Non‑existing prefix must yield null", root.find("non.existent"));
    }
}
