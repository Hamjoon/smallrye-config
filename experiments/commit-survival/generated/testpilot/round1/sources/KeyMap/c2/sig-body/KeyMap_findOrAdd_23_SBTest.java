package io.smallrye.config;

import io.smallrye.config.KeyMap;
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

        // Verify the chain was created correctly
        KeyMap<Object> level1 = root.getNext("alpha");
        assertNotNull("First level node should exist", level1);
        KeyMap<Object> level2 = level1.getNext("beta");
        assertNotNull("Second level node should exist", level2);
        KeyMap<Object> level3 = level2.getNext("gamma");
        assertNotNull("Third level (leaf) node should exist", level3);

        // The leaf returned by findOrAdd must be the same instance as the deepest node
        assertSame("Returned leaf should be the deepest node", level3, leaf);

        // A second call with the same keys must return the same leaf (no new nodes created)
        KeyMap<Object> leafAgain = root.findOrAdd(keys, off, len);
        assertSame("Repeated findOrAdd should return the same leaf instance", leaf, leafAgain);
    }
}
