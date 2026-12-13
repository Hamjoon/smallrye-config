package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class KeyMap_findOrAdd_18_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First lookup – creates the nested structure "parent.child"
        NameIterator path = NameIterator.of("parent.child", '.');
        KeyMap<String> leaf = root.findOrAdd(path);
        assertNotNull("The leaf map returned for a new path must not be null", leaf);

        // Re‑lookup the same path – should return the *same* leaf instance
        NameIterator samePath = NameIterator.of("parent.child", '.');
        KeyMap<String> leafAgain = root.findOrAdd(samePath);
        assertSame("Repeated findOrAdd on the same path must return the same instance", leaf, leafAgain);

        // A different path must yield a different leaf node
        NameIterator otherPath = NameIterator.of("parent.other", '.');
        KeyMap<String> otherLeaf = root.findOrAdd(otherPath);
        assertNotSame("A different path must produce a different leaf instance", leaf, otherLeaf);
    }
}
