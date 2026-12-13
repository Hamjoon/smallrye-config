package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_18_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First insertion of a hierarchical key "my.service.timeout"
        NameIterator firstIter = new NameIterator("my.service.timeout");
        KeyMap<Object> firstNode = root.findOrAdd(firstIter);
        assertNotNull("The node returned for a non‑empty path must not be null", firstNode);
        assertNotSame("The node for a child path must be different from the root", root, firstNode);

        // Second insertion of the same hierarchical key should return the *same* node instance
        NameIterator secondIter = new NameIterator("my.service.timeout");
        KeyMap<Object> secondNode = root.findOrAdd(secondIter);
        assertSame("Repeated insertion of the same path must return the same node instance",
                firstNode, secondNode);

        // Insertion of a different path should yield a different node
        NameIterator otherIter = new NameIterator("my.service.retries");
        KeyMap<Object> otherNode = root.findOrAdd(otherIter);
        assertNotNull("Node for a different path must not be null", otherNode);
        assertNotSame("Different paths must produce different node instances", firstNode, otherNode);
    }
}
