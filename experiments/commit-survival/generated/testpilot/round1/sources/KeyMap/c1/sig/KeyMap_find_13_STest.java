package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_STest {

    /**
     * Simple {@link NameIterator} implementation that iterates over a supplied
     * array of name parts.  It implements only the methods required by
     * {@link KeyMap#find(NameIterator)}.
     */
    private static final class SimpleNameIterator implements NameIterator {
        private final String[] parts;
        private int index = 0;

        SimpleNameIterator(String... parts) {
            this.parts = parts != null ? parts : new String[0];
        }

        @Override
        public boolean hasNext() {
            return index < parts.length;
        }

        @Override
        public String next() {
            if (!hasNext()) {
                throw new IllegalStateException("No more elements");
            }
            return parts[index++];
        }

        // The real NameIterator also implements java.util.Iterator<String>.
        // Providing the default remove implementation satisfies the interface.
        @Override
        public void remove() {
            throw new UnsupportedOperationException();
        }
    }

    @Test
    public void testFind() {
        // Build a KeyMap with a hierarchical key: "foo.bar"
        KeyMap<String> root = new KeyMap<>();
        root.put(new SimpleNameIterator("foo", "bar"), "baz");

        // 1. Finding the sub‑map for the first segment ("foo") must succeed.
        KeyMap<String> subMap = root.find(new SimpleNameIterator("foo"));
        assertNotNull("Sub‑map for existing prefix 'foo' should not be null", subMap);

        // 2. Finding the leaf map for the full key ("foo.bar") must also succeed.
        KeyMap<String> leafMap = root.find(new SimpleNameIterator("foo", "bar"));
        assertNotNull("Leaf map for existing key 'foo.bar' should not be null", leafMap);

        // 3. Looking for a non‑existent key must return null.
        KeyMap<String> missingMap = root.find(new SimpleNameIterator("non", "existent"));
        assertNull("Map for non‑existent key should be null", missingMap);

        // 4. An empty iterator should return the map itself (no navigation required).
        KeyMap<String> selfMap = root.find(new SimpleNameIterator());
        assertSame("Empty iterator should return the original map", root, selfMap);
    }
}
