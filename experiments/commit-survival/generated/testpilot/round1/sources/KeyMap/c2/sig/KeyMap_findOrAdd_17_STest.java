package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_STest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // 1. An empty path should return the map itself
        KeyMap<String> sameRoot = root.findOrAdd("");
        assertSame("Empty path must return the original map", root, sameRoot);

        // 2. Adding a nested path creates a new child map
        KeyMap<String> child = root.findOrAdd("foo.bar");
        assertNotNull("Child map for 'foo.bar' must not be null", child);
        assertNotSame("Child map must be a different instance from the root", root, child);

        // 3. Re‑invoking findOrAdd with the same path returns the same instance
        KeyMap<String> childAgain = root.findOrAdd("foo.bar");
        assertSame("Repeated call with identical path must return the same child map", child, childAgain);

        // 4. A different sub‑path yields a different child map
        KeyMap<String> other = root.findOrAdd("foo.baz");
        assertNotSame("Different sub‑path must produce a distinct child map", child, other);

        // 5. A deeper path creates a further nested map
        KeyMap<String> deep = root.findOrAdd("foo.bar.baz");
        assertNotNull("Deeply nested map must not be null", deep);
        assertNotSame("Deep map must be distinct from its parent", child, deep);

        // 6. The deep map is reachable via the intermediate child map as well
        KeyMap<String> deepViaChild = child.findOrAdd("baz");
        assertSame("Deep map should be the same instance when accessed via the intermediate child",
                deep, deepViaChild);
    }
}
