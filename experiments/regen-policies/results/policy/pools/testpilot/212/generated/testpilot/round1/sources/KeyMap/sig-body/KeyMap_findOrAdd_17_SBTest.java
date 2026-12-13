package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First call creates the hierarchy a -> b -> c
        KeyMap<String> leaf = root.findOrAdd("a.b.c");
        assertNotNull("Leaf map should not be null", leaf);

        // Re‑calling with the same path must return the same instance
        KeyMap<String> leafAgain = root.findOrAdd("a.b.c");
        assertSame("Repeated call must return the same leaf instance", leaf, leafAgain);

        // The intermediate node a.b must be a distinct map
        KeyMap<String> nodeAB = root.findOrAdd("a.b");
        assertNotNull("Intermediate node a.b must exist", nodeAB);
        assertNotSame("Node a.b must be different from leaf a.b.c", nodeAB, leaf);

        // The leaf should be reachable from the intermediate node as its child "c"
        KeyMap<String> leafFromAB = nodeAB.findOrAdd("c");
        assertSame("Leaf obtained via a.b should be the same as the original leaf", leaf, leafFromAB);

        // Adding a deeper path creates a new child under the leaf
        KeyMap<String> deeper = root.findOrAdd("a.b.c.d");
        assertNotNull("Deeper map a.b.c.d must not be null", deeper);

        // The deeper node must be reachable directly from the leaf
        KeyMap<String> deeperFromLeaf = leaf.findOrAdd("d");
        assertSame("Deeper node obtained via leaf must be the same instance", deeper, deeperFromLeaf);
    }
}
