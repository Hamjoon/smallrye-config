package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Integer> root = new KeyMap<>();

        // First call creates a new child map for the given path
        KeyMap<Integer> child1 = root.findOrAdd("foo.bar");
        assertNotNull("findOrAdd should never return null for a valid path", child1);

        // Re‑calling with the same path must return the *same* child instance
        KeyMap<Integer> child2 = root.findOrAdd("foo.bar");
        assertSame("Subsequent calls with the same path must return the same instance",
                child1, child2);

        // A different path must yield a different child map
        KeyMap<Integer> child3 = root.findOrAdd("foo.baz");
        assertNotSame("Different paths must produce different child maps", child1, child3);

        // Deeper (nested) paths should also be handled correctly
        KeyMap<Integer> deeper1 = root.findOrAdd("foo.bar.baz");
        assertNotNull("Nested paths must also produce a non‑null map", deeper1);

        // Re‑calling the same nested path must return the same instance
        KeyMap<Integer> deeper2 = root.findOrAdd("foo.bar.baz");
        assertSame("Nested path calls must be idempotent", deeper1, deeper2);
    }
}
