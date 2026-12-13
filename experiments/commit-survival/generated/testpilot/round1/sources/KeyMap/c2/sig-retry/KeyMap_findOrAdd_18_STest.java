package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link KeyMap#findOrAdd(NameIterator)}.
 */
public class KeyMap_findOrAdd_18_STest {

    @Test
    public void testFindOrAdd() {
        // root map – the object under test
        KeyMap<String> root = new KeyMap<>();

        // First insertion of the path "foo.bar"
        NameIterator it1 = NameIterator.of("foo.bar");
        KeyMap<String> leaf1 = root.findOrAdd(it1);
        assertNotNull("The leaf map for path foo.bar must not be null", leaf1);

        // Re‑using the same logical path must return the *same* leaf instance
        NameIterator it1Again = NameIterator.of("foo.bar");
        KeyMap<String> leaf1Again = root.findOrAdd(it1Again);
        assertSame("Repeated findOrAdd on the same path must return the same instance",
                leaf1, leaf1Again);

        // Adding a different leaf under the same first segment must create a new map
        NameIterator it2 = NameIterator.of("foo.baz");
        KeyMap<String> leaf2 = root.findOrAdd(it2);
        assertNotNull("The leaf map for path foo.baz must not be null", leaf2);
        assertNotSame("Different leaf paths must result in different map instances",
                leaf1, leaf2);

        // Adding a completely independent top‑level key must also create a new map
        NameIterator it3 = NameIterator.of("qux");
        KeyMap<String> leaf3 = root.findOrAdd(it3);
        assertNotNull("The leaf map for top‑level key qux must not be null", leaf3);
        assertNotSame("Independent top‑level keys must produce distinct map instances",
                leaf1, leaf3);
        assertNotSame("Independent top‑level keys must produce distinct map instances",
                leaf2, leaf3);
    }
}
