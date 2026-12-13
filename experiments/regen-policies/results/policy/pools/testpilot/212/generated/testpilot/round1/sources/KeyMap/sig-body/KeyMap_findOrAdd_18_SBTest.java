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

        // First insertion of the path "foo.bar"
        NameIterator it1 = new NameIterator("foo.bar");
        KeyMap<Object> node1 = root.findOrAdd(it1);
        assertNotNull("The node returned for the first path must not be null", node1);

        // Re‑insert the same path – should return the *same* node instance
        NameIterator it2 = new NameIterator("foo.bar");
        KeyMap<Object> node2 = root.findOrAdd(it2);
        assertSame("Re‑adding the same path must return the identical node", node1, node2);

        // Insert a different path "foo.baz" – must yield a different node
        NameIterator it3 = new NameIterator("foo.baz");
        KeyMap<Object> node3 = root.findOrAdd(it3);
        assertNotNull("The node returned for a different path must not be null", node3);
        assertNotSame("A different path must produce a different node", node1, node3);
    }
}
