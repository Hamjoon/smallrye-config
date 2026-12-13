package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_STest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First call – should create a new sub‑map for the given key path
        KeyMap<String> first = root.findOrAdd("a", "b");
        assertNotNull("The sub‑map returned for a new path must not be null", first);

        // Second call with the same key path – must return the *same* sub‑map instance
        KeyMap<String> second = root.findOrAdd("a", "b");
        assertSame("findOrAdd must return the same instance for identical key paths", first, second);

        // A different key path must yield a different sub‑map
        KeyMap<String> different = root.findOrAdd("a", "c");
        assertNotSame("Different key paths must produce different sub‑maps", first, different);

        // Nested findOrAdd on an existing sub‑map
        KeyMap<String> nested = first.findOrAdd("c");
        assertNotNull("Nested findOrAdd must not return null", nested);

        // The nested map must be reachable directly from the root with the full path
        KeyMap<String> viaRoot = root.findOrAdd("a", "b", "c");
        assertSame("The nested map must be identical to the one obtained via the full path", nested, viaRoot);
    }
}
