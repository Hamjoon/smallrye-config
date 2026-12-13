package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First insertion – a two‑segment key
        KeyMap<Object> firstNode = root.findOrAdd("first", "second");

        // The same key sequence must return the *same* node instance
        KeyMap<Object> sameNode = root.findOrAdd("first", "second");
        assertSame("findOrAdd should return the existing node for the same key path", firstNode, sameNode);

        // A different key sequence must yield a different node
        KeyMap<Object> differentNode = root.findOrAdd("first", "third");
        assertNotSame("Different key path must produce a different node", firstNode, differentNode);

        // Adding a deeper hierarchy should not affect previously created nodes
        KeyMap<Object> deepNode = root.findOrAdd("first", "second", "third", "fourth");
        assertNotNull("Deep node should be created", deepNode);
        // The parent part of the deep path must be the same as the node created earlier
        KeyMap<Object> parentNode = root.findOrAdd("first", "second");
        assertSame("Parent node of a deeper path must be the same instance as previously created", firstNode, parentNode);
    }
}
