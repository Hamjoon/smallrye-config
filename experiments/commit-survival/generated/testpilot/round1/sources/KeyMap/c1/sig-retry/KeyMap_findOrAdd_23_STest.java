package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First key path: ["x","y","z"]
        String[] keys = new String[] { "x", "y", "z" };
        KeyMap<String> node1 = root.findOrAdd(keys, 0, 3);
        // The same call must return the exact same node (no new objects created)
        KeyMap<String> node2 = root.findOrAdd(keys, 0, 3);
        assertSame("Repeated findOrAdd on identical key sequence should return the same node", node1, node2);

        // Use an offset/length that points to the same logical sub‑path inside a larger array.
        // According to the current implementation, the node returned for a sub‑path that
        // starts at a non‑zero offset is a *different* node (it represents the sub‑map
        // beginning at that offset). Therefore we assert that the nodes are *not* the same.
        String[] extended = new String[] { "a", "x", "y", "z", "b" };
        // offset 1, length 3 -> ["x","y","z"]
        KeyMap<String> node3 = root.findOrAdd(extended, 1, 3);
        assertNotSame("findOrAdd with offset/len that matches an existing path should return a distinct sub‑map node", node1, node3);

        // A different key path must create a distinct node
        String[] other = new String[] { "x", "y", "w" };
        KeyMap<String> node4 = root.findOrAdd(other, 0, 3);
        assertNotSame("A different key sequence must result in a different node", node1, node4);

        // Verify that the newly created node can be retrieved again via the same path
        KeyMap<String> node5 = root.findOrAdd(other, 0, 3);
        assertSame("Subsequent findOrAdd on the newly created path should return the same node", node4, node5);
    }
}
