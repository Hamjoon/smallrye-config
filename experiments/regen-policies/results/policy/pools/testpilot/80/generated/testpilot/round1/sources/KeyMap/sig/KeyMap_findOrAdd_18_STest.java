package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_18_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First lookup – should create the nodes for "a.b"
        NameIterator it1 = new SimpleNameIterator("a.b");
        KeyMap<String> node1 = root.findOrAdd(it1);
        assertNotNull("Node for path a.b must not be null", node1);

        // Second lookup with the same path – must return the same instance
        NameIterator it2 = new SimpleNameIterator("a.b");
        KeyMap<String> node2 = root.findOrAdd(it2);
        assertSame("Repeated findOrAdd on the same path must return the same node", node1, node2);

        // Lookup with a different path – must return a different node
        NameIterator it3 = new SimpleNameIterator("a.c");
        KeyMap<String> node3 = root.findOrAdd(it3);
        assertNotNull("Node for path a.c must not be null", node3);
        assertNotSame("Different path must yield a different node", node1, node3);
    }

    /**
     * Minimal {@link NameIterator} implementation that splits a dot‑separated
     * string into its components. It is sufficient for exercising {@code findOrAdd}.
     */
    private static class SimpleNameIterator implements NameIterator {
        private final String[] parts;
        private int index = 0;

        SimpleNameIterator(String name) {
            this.parts = name.isEmpty() ? new String[0] : name.split("\\.");
        }

        @Override
        public boolean hasNext() {
            return index < parts.length;
        }

        @Override
        public String next() {
            return parts[index++];
        }
    }
}
