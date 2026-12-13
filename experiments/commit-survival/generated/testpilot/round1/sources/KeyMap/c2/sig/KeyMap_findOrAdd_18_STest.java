package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator)}.
 */
public class KeyMap_findOrAdd_18_STest {

    /**
     * Simple {@link NameIterator} implementation that iterates over a fixed array of
     * name parts.  It implements only the methods that {@code KeyMap.findOrAdd}
     * uses ( {@code hasNext()}, {@code next()} and {@code isLast()} ).
     */
    private static class SimpleNameIterator implements NameIterator {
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
            return parts[index++];
        }

        @Override
        public boolean isLast() {
            // true when the next call to {@code next()} would return the final element
            return index == parts.length - 1;
        }
    }

    @Test
    public void testFindOrAdd() {
        // root map – the object under test
        KeyMap<String> root = new KeyMap<>();

        // First insertion of the path "foo.bar"
        NameIterator it1 = new SimpleNameIterator("foo", "bar");
        KeyMap<String> leaf1 = root.findOrAdd(it1);
        assertNotNull("The leaf map for path foo.bar must not be null", leaf1);

        // Re‑using the same logical path must return the *same* leaf instance
        NameIterator it1Again = new SimpleNameIterator("foo", "bar");
        KeyMap<String> leaf1Again = root.findOrAdd(it1Again);
        assertSame("Repeated findOrAdd on the same path must return the same instance",
                leaf1, leaf1Again);

        // Adding a different leaf under the same first segment must create a new map
        NameIterator it2 = new SimpleNameIterator("foo", "baz");
        KeyMap<String> leaf2 = root.findOrAdd(it2);
        assertNotNull("The leaf map for path foo.baz must not be null", leaf2);
        assertNotSame("Different leaf paths must result in different map instances",
                leaf1, leaf2);

        // Adding a completely independent top‑level key must also create a new map
        NameIterator it3 = new SimpleNameIterator("qux");
        KeyMap<String> leaf3 = root.findOrAdd(it3);
        assertNotNull("The leaf map for top‑level key qux must not be null", leaf3);
        assertNotSame("Independent top‑level keys must produce distinct map instances",
                leaf1, leaf3);
        assertNotSame("Independent top‑level keys must produce distinct map instances",
                leaf2, leaf3);
    }
}
