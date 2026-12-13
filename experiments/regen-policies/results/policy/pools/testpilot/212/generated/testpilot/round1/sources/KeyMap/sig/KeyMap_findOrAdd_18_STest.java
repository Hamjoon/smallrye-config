package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_18_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root map
        KeyMap<String> root = new KeyMap<>();

        // First insertion – a new path should create a leaf node
        KeyMap<String> leaf1 = root.findOrAdd(new KeyMap.NameIterator("one.two"));
        assertNotNull("The leaf node returned for a new path must not be null", leaf1);

        // Re‑using the same path must return the exact same leaf instance
        KeyMap<String> leaf2 = root.findOrAdd(new KeyMap.NameIterator("one.two"));
        assertSame("Calling findOrAdd with the same path should return the same instance", leaf1, leaf2);

        // A different path must yield a different leaf node
        KeyMap<String> leaf3 = root.findOrAdd(new KeyMap.NameIterator("one.three"));
        assertNotSame("A different path should produce a different leaf instance", leaf1, leaf3);
    }
}
