package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // 1. Add a two‑level path "a","b"
        KeyMap<String> nodeAB = root.findOrAdd("a", "b");
        assertNotNull("Node for path a->b must not be null", nodeAB);

        // 2. Re‑request the same path – should get the identical instance
        KeyMap<String> nodeAB2 = root.findOrAdd("a", "b");
        assertSame("Repeated findOrAdd with the same keys must return the same instance", nodeAB, nodeAB2);

        // 3. Retrieve the intermediate node "a"
        KeyMap<String> nodeA = root.findOrAdd("a");
        assertNotNull("Intermediate node for key 'a' must not be null", nodeA);

        // 4. From the intermediate node, add the child "b" – must be the same as nodeAB
        KeyMap<String> nodeABViaA = nodeA.findOrAdd("b");
        assertSame("Node obtained via intermediate map must be identical to the original nodeAB", nodeAB, nodeABViaA);

        // 5. A different top‑level key must produce a different node
        KeyMap<String> nodeC = root.findOrAdd("c");
        assertNotSame("Different top‑level keys must yield different map instances", nodeA, nodeC);
    }
}
