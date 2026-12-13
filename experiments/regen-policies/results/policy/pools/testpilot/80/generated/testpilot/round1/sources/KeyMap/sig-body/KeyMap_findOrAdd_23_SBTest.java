package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<Object> root = new KeyMap<>();

        // The key hierarchy we will add / look‑up
        String[] keys = new String[] { "first", "second", "third" };
        int off = 0;
        int len = keys.length;

        // First call should create the whole chain and return the leaf node
        KeyMap<Object> leaf = root.findOrAdd(keys, off, len);
        assertNotNull("Leaf node must not be null", leaf);

        // Verify that each intermediate node exists
        KeyMap<Object> firstNode = root.getNext("first");
        assertNotNull("First level node must exist", firstNode);

        KeyMap<Object> secondNode = firstNode.getNext("second");
        assertNotNull("Second level node must exist", secondNode);

        // The leaf returned by findOrAdd must be the same instance that is reachable
        // via the chain of getNext calls
        assertSame("Leaf node should be reachable via the chain",
                leaf, secondNode.getNext("third"));

        // A second call with the same key array must return the exact same leaf instance
        KeyMap<Object> leafAgain = root.findOrAdd(keys, off, len);
        assertSame("Repeated findOrAdd must return the same leaf instance", leaf, leafAgain);
    }
}
