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

        // leaf maps that actually hold the values under an empty key
        KeyMap<String> leafC = new KeyMap<>();
        leafC.put("", "value1");

        KeyMap<String> leafD = new KeyMap<>();
        leafD.put("", "value2");

        KeyMap<String> leafX = new KeyMap<>();
        leafX.put("", "value3");

        // associate the hierarchical keys with the leaf maps
        root.put("a.b.c", leafC);
        root.put("a.b.d", leafD);
        root.put("x", leafX);

        // Existing prefix – should return a sub‑map containing the remaining keys
        KeyMap<String> sub = root.find("a.b");
        assertThat("Sub‑map for existing prefix must not be null", sub, Matchers.notNullValue());

        // The sub‑map stores leaf maps; retrieve the actual values via the empty key
        assertEquals("value1", sub.get("c").get(""));
        assertEquals("value2", sub.get("d").get(""));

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
