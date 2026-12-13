package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#find(Iterable)}.
 */
public class KeyMap_find_16_STest {

    @Test
    public void testFind() {
        // Create a root KeyMap and populate it with a few hierarchical keys.
        // The values stored are empty KeyMap instances because the generic type
        // of KeyMap represents the type of child maps, not leaf values.
        KeyMap<String> root = new KeyMap<>();
        root.put("a.b.c", new KeyMap<>());
        root.put("a.b.d", new KeyMap<>());
        root.put("x", new KeyMap<>());

        // 1. Finding an existing deep key should return a non‑null node
        KeyMap<String> nodeABC = root.find(Arrays.asList("a", "b", "c"));
        assertNotNull("Existing path a.b.c should return a non‑null node", nodeABC);

        // 2. Finding the parent of the above key should also be non‑null
        KeyMap<String> nodeAB = root.find(Arrays.asList("a", "b"));
        assertNotNull("Existing path a.b should return a non‑null node", nodeAB);

        // 3. The node returned for the parent should be able to locate its children
        assertNotNull("Child c under a.b should be reachable", nodeAB.find(Collections.singletonList("c")));
        assertNotNull("Child d under a.b should be reachable", nodeAB.find(Collections.singletonList("d")));

        // 4. Looking up a non‑existent path must yield null
        KeyMap<String> missing = root.find(Arrays.asList("a", "z"));
        assertNull("Non‑existent path a.z should return null", missing);

        // 5. An empty iterable represents the root itself
        KeyMap<String> rootAgain = root.find(Collections.emptyList());
        assertSame("Empty path should return the original root map", root, rootAgain);
    }
}
