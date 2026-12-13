package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_23_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap for String values
        KeyMap<String> root = new KeyMap<>();

        // Full key path: ["a", "b", "c"]
        String[] fullPath = new String[] { "a", "b", "c" };
        // Partial key path: ["a", "b"]
        String[] partialPath = new String[] { "a", "b" };
        // Offset key path: ["b", "c"] (starting at index 1, length 2)
        String[] offsetPath = new String[] { "a", "b", "c" };

        // 1. Add the full path and verify a non‑null node is returned
        KeyMap<String> nodeFull = root.findOrAdd(fullPath, 0, fullPath.length);
        assertNotNull("Node for full path should not be null", nodeFull);

        // 2. Adding the same full path again must return the *same* node instance
        KeyMap<String> nodeFullAgain = root.findOrAdd(fullPath, 0, fullPath.length);
        assertSame("Repeated add of the same full path should return the same node", nodeFull, nodeFullAgain);

        // 3. Add a partial path and verify it is a distinct node from the full path node
        KeyMap<String> nodePartial = root.findOrAdd(partialPath, 0, partialPath.length);
        assertNotNull("Node for partial path should not be null", nodePartial);
        assertNotSame("Partial path node must be different from full path node", nodeFull, nodePartial);

        // 4. Adding the same partial path again must return the same node as before
        KeyMap<String> nodePartialAgain = root.findOrAdd(partialPath, 0, partialPath.length);
        assertSame("Repeated add of the same partial path should return the same node", nodePartial, nodePartialAgain);

        // 5. Use offset and length to add a sub‑path ["b","c"] and verify it is distinct from both previous nodes
        KeyMap<String> nodeOffset = root.findOrAdd(offsetPath, 1, 2);
        assertNotNull("Node for offset path should not be null", nodeOffset);
        assertNotSame("Offset path node must be different from full path node", nodeFull, nodeOffset);
        assertNotSame("Offset path node must be different from partial path node", nodePartial, nodeOffset);

        // 6. Adding the offset path again must return the same instance
        KeyMap<String> nodeOffsetAgain = root.findOrAdd(offsetPath, 1, 2);
        assertSame("Repeated add of the same offset path should return the same node", nodeOffset, nodeOffsetAgain);
    }
}
