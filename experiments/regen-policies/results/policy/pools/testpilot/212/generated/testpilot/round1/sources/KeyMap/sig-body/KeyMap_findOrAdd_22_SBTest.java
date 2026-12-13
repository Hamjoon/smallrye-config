package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a fresh root map
        KeyMap<Object> root = new KeyMap<>();

        // 1. Calling findOrAdd with no keys should return the map itself
        KeyMap<Object> sameRoot = root.findOrAdd();
        assertSame("findOrAdd() with no arguments must return the same instance", root, sameRoot);

        // 2. Adding a nested key path creates a new sub‑map
        KeyMap<Object> child = root.findOrAdd("first", "second");
        assertNotNull("Child map must not be null", child);
        assertNotSame("Child map must be a different instance from the root", root, child);

        // 3. Re‑requesting the same key path must return the exact same sub‑map instance
        KeyMap<Object> sameChild = root.findOrAdd("first", "second");
        assertSame("Repeated findOrAdd on the same path must return the same instance", child, sameChild);

        // 4. A partial path must return the intermediate map, which is the parent of the deeper map
        KeyMap<Object> intermediate = root.findOrAdd("first");
        assertNotNull("Intermediate map must not be null", intermediate);
        assertNotSame("Intermediate map must be a different instance from the root", root, intermediate);
        // The intermediate map should be the same instance that was created when we added the deeper path
        assertSame("Intermediate map must be the same instance created earlier", intermediate, child.findOrAdd());

        // 5. Different top‑level keys must produce distinct sub‑maps
        KeyMap<Object> other = root.findOrAdd("other");
        assertNotNull(other);
        assertNotSame("Different top‑level keys must yield different sub‑maps", intermediate, other);
    }
}
