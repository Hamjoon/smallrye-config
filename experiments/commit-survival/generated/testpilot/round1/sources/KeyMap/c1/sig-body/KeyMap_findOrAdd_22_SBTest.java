package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root map with a generic value type
        KeyMap<String> root = new KeyMap<>();

        // 1. Empty key array should return the root itself
        KeyMap<String> empty = root.findOrAdd(new String[0]);
        assertSame("Empty keys should return the root node", root, empty);

        // 2. Add a nested key path and store a value
        KeyMap<String> leaf = root.findOrAdd("level1", "level2", "level3");
        assertNotNull("Node for nested keys should not be null", leaf);
        leaf.setValue("testValue");

        // 3. Re‑lookup the same path – should return the *same* node instance
        KeyMap<String> sameLeaf = root.findOrAdd("level1", "level2", "level3");
        assertSame("Repeated findOrAdd should return the same node instance", leaf, sameLeaf);
        assertEquals("Value stored in node should be retrievable", "testValue", sameLeaf.getValue());

        // 4. A parent path must be a *different* node and must not inherit the child’s value
        KeyMap<String> parent = root.findOrAdd("level1", "level2");
        assertNotSame("Parent node should be different from child node", leaf, parent);
        assertNull("Parent node should not have the child's value", parent.getValue());

        // 5. Adding a sibling under the same first‑level key must not affect the existing leaf
        KeyMap<String> sibling = root.findOrAdd("level1", "other");
        assertNotSame("Sibling node should be distinct from leaf node", leaf, sibling);
        sibling.setValue("siblingValue");
        assertEquals("Sibling value should be stored correctly", "siblingValue", sibling.getValue());
        assertEquals("Original leaf value should remain unchanged", "testValue", leaf.getValue());
    }
}
