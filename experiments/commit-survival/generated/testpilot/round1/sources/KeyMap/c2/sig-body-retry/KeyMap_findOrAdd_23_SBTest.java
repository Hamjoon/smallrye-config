package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // Define a hierarchy of keys
        String[] keys = new String[] { "alpha", "beta", "gamma" };
        int off = 0;
        int len = keys.length;

        // First call should create the full chain and return the leaf node
        KeyMap<Object> leaf = root.findOrAdd(keys, off, len);
        assertNotNull("Leaf node should not be null", leaf);

        // Verify the chain was created correctly using findOrAdd on prefixes
        KeyMap<Object> level1 = root.findOrAdd(keys, off, 1); // only "alpha"
        assertNotNull("First level node should exist", level1);
        KeyMap<Object> level2 = root.findOrAdd(keys, off, 2); // "alpha","beta"
        assertNotNull("Second level node should exist", level2);
        KeyMap<Object> level3 = root.findOrAdd(keys, off, 3); // "alpha","beta","gamma"
        assertNotNull("Third level (leaf) node should exist", level3);

        // The leaf returned by findOrAdd must be the same instance as the deepest node
        assertSame("Returned leaf should be the deepest node", level3, leaf);

        // A second call with the same keys must return the same leaf (no new nodes created)
        KeyMap<Object> leafAgain = root.findOrAdd(keys, off, len);
        assertSame("Repeated findOrAdd should return the same leaf instance", leaf, leafAgain);
    }
}
