package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#findOrAdd(Iterable)}.
 */
public class KeyMap_findOrAdd_21_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<String> root = new KeyMap<>();

        // First insertion – a two‑segment key "a.b"
        KeyMap<String> nodeAB = root.findOrAdd(Arrays.asList("a", "b"));
        assertNotNull("findOrAdd should never return null", nodeAB);

        // Re‑request the same key – should return the *same* node instance
        KeyMap<String> nodeABAgain = root.findOrAdd(Arrays.asList("a", "b"));
        assertSame("Repeated findOrAdd on the same key must return the same node",
                nodeAB, nodeABAgain);

        // Insert a different key that shares the first segment "a.c"
        KeyMap<String> nodeAC = root.findOrAdd(Arrays.asList("a", "c"));
        assertNotNull(nodeAC);
        assertNotSame("Different keys must yield different nodes", nodeAB, nodeAC);

        // Verify that the intermediate node "a" is shared between the two paths
        KeyMap<String> nodeAFromAB = root.findOrAdd(Collections.singletonList("a"));
        KeyMap<String> nodeAFromAC = root.findOrAdd(Collections.singletonList("a"));
        assertSame("Intermediate node 'a' must be the same for both paths",
                nodeAFromAB, nodeAFromAC);
        // The intermediate node must also be the parent of the leaf nodes
        assertSame("Leaf node 'b' should be a child of the intermediate node 'a'",
                nodeAB, nodeAFromAB.findOrAdd(Collections.singletonList("b")));
        assertSame("Leaf node 'c' should be a child of the intermediate node 'a'",
                nodeAC, nodeAFromAC.findOrAdd(Collections.singletonList("c")));
    }
}
