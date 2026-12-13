package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterator)}.
 */
public class KeyMap_findOrAdd_20_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<String> root = new KeyMap<>();

        // 1. Empty iterator – should return the original map instance
        Iterator<String> emptyIter = Collections.emptyIterator();
        KeyMap<String> emptyResult = root.findOrAdd(emptyIter);
        assertSame("An empty iterator must return the original map", root, emptyResult);

        // 2. Non‑empty iterator – creates a new node hierarchy
        Iterator<String> iter1 = Arrays.asList("alpha", "beta", "gamma").iterator();
        KeyMap<String> node1 = root.findOrAdd(iter1);
        assertNotNull("findOrAdd must return a non‑null node for a non‑empty iterator", node1);

        // 3. Re‑invoke with the same key sequence – must return the *same* node instance
        Iterator<String> iter2 = Arrays.asList("alpha", "beta", "gamma").iterator();
        KeyMap<String> node2 = root.findOrAdd(iter2);
        assertSame("Subsequent findOrAdd with the same path should return the same node", node1, node2);
    }
}
