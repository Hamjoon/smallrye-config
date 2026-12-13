package io.smallrye.config;

import org.junit.Test;

import java.util.Arrays;
import java.util.Iterator;

import static org.junit.Assert.*;

public class KeyMap_find_15_STest {

    /**
     * Helper that creates a leaf {@link KeyMap} containing a single entry
     * whose key is the empty string.  This is the way {@code KeyMap} stores
     * the actual value for a fully‑qualified key.
     */
    private static <V> KeyMap<V> leaf(V value) {
        KeyMap<V> leaf = new KeyMap<>();
        leaf.put("", value);               // the empty string is the leaf marker
        return leaf;
    }

    @Test
    public void testFind() {
        // -----------------------------------------------------------------
        // Build a hierarchical KeyMap:
        //   alpha                -> "value‑alpha"
        //   beta.gamma           -> "value‑beta‑gamma"
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>();

        // simple key "alpha"
        root.put("alpha", leaf("value-alpha"));

        // nested key "beta.gamma"
        KeyMap<String> beta = new KeyMap<>();
        beta.put("gamma", leaf("value-beta-gamma"));
        root.put("beta", beta);

        // -----------------------------------------------------------------
        // 1. Find a simple key
        // -----------------------------------------------------------------
        Iterator<String> simpleIter = Arrays.asList("alpha").iterator();
        KeyMap<String> simpleLeaf = root.find(simpleIter);
        assertNotNull("Simple key should be found", simpleLeaf);
        assertEquals("value-alpha", simpleLeaf.get(""));

        // -----------------------------------------------------------------
        // 2. Find a nested key using two iterator elements
        // -----------------------------------------------------------------
        Iterator<String> nestedIter = Arrays.asList("beta", "gamma").iterator();
        KeyMap<String> nestedLeaf = root.find(nestedIter);
        assertNotNull("Nested key should be found", nestedLeaf);
        assertEquals("value-beta-gamma", nestedLeaf.get(""));

        // -----------------------------------------------------------------
        // 3. Attempt to find a non‑existent key – should return null
        // -----------------------------------------------------------------
        Iterator<String> missingIter = Arrays.asList("delta").iterator();
        KeyMap<String> missingLeaf = root.find(missingIter);
        assertNull("Missing key should return null", missingLeaf);
    }
}
