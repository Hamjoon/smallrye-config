package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First insertion – a three‑segment key
        String[] keys = {"a", "b", "c"};
        KeyMap<String> node1 = root.findOrAdd(keys, 0, keys.length);
        assertNotNull("Node for ['a','b','c'] should not be null", node1);

        // Re‑lookup the same key – should return the exact same node instance
        KeyMap<String> node2 = root.findOrAdd(keys, 0, keys.length);
        assertSame("Repeated lookup must return the same node instance", node1, node2);

        // Use an extended array with offset/length that points to the same logical key.
        // The `findOrAdd` method expects the *end* index (exclusive) as the third argument,
        // therefore we pass offset + numberOfElements (1 + 3 = 4).
        String[] extended = {"x", "a", "b", "c", "y"};
        KeyMap<String> node3 = root.findOrAdd(extended, 1, 4);
        assertSame("Lookup with offset/len must return the same node instance", node1, node3);

        // Insert a different key – should create a distinct node
        String[] other = {"a", "b", "d"};
        KeyMap<String> node4 = root.findOrAdd(other, 0, other.length);
        assertNotNull("Node for ['a','b','d'] should not be null", node4);
        assertNotSame("Different key must yield a different node", node1, node4);

        // Verify that a zero‑length lookup returns the original map (root)
        KeyMap<String> nodeRoot = root.findOrAdd(new String[0], 0, 0);
        assertSame("Zero‑length lookup should return the root map itself", root, nodeRoot);
    }
}
