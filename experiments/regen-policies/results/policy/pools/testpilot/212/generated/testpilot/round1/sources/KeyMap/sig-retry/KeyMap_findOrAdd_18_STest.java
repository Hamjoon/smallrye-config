package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Iterator;

/**
 * Fixed test for {@link KeyMap#findOrAdd(Iterator)}.
 * <p>
 * The original test used {@code KeyMap.NameIterator}, which no longer exists.
 * Instead we split the dot‑separated key string ourselves and pass an {@link Iterator}
 * of the individual name parts to {@code findOrAdd}.
 */
public class KeyMap_findOrAdd_18_STest {

    /** Utility to turn a dotted key into an {@link Iterator} of its parts. */
    private static Iterator<String> iterator(String dottedKey) {
        return Arrays.asList(dottedKey.split("\\.")).iterator();
    }

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First insertion – a new path should create a leaf node
        KeyMap<String> leaf1 = root.findOrAdd(iterator("one.two"));
        assertNotNull("The leaf node returned for a new path must not be null", leaf1);

        // Re‑using the same path must return the exact same leaf instance
        KeyMap<String> leaf2 = root.findOrAdd(iterator("one.two"));
        assertSame("Calling findOrAdd with the same path should return the same instance", leaf1, leaf2);

        // A different path must yield a different leaf node
        KeyMap<String> leaf3 = root.findOrAdd(iterator("one.three"));
        assertNotSame("A different path should produce a different leaf instance", leaf1, leaf3);
    }
}
