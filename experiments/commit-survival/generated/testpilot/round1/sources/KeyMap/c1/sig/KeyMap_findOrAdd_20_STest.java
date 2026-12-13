package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Tests for {@link KeyMap#findOrAdd(java.util.Iterator)}.
 */
public class KeyMap_findOrAdd_20_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh KeyMap instance (the root of the tree)
        KeyMap<String> root = new KeyMap<>();

        // ---- 1. Normal path creation ----
        List<String> path = Arrays.asList("a", "b", "c");
        Iterator<String> iter1 = path.iterator();
        KeyMap<String> leaf1 = root.findOrAdd(iter1);

        // The leaf should be a distinct node (not the root) and not null
        assertNotNull("Leaf node must not be null", leaf1);
        assertNotSame("Leaf node must be different from the root for a non‑empty path", root, leaf1);

        // ---- 2. Idempotence – same path returns the same node ----
        Iterator<String> iter2 = path.iterator(); // new iterator over the same data
        KeyMap<String> leaf2 = root.findOrAdd(iter2);
        assertSame("Repeated findOrAdd with the same path must return the same node", leaf1, leaf2);

        // ---- 3. Different path creates a different node ----
        List<String> otherPath = Arrays.asList("a", "b", "d");
        Iterator<String> iter3 = otherPath.iterator();
        KeyMap<String> leaf3 = root.findOrAdd(iter3);
        assertNotNull("Leaf for a different path must not be null", leaf3);
        assertNotSame("Different path must yield a different leaf node", leaf1, leaf3);

        // ---- 4. Empty iterator returns the root itself ----
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<String> resultForEmpty = root.findOrAdd(emptyIter);
        assertSame("Empty iterator should return the root node", root, resultForEmpty);
    }
}
