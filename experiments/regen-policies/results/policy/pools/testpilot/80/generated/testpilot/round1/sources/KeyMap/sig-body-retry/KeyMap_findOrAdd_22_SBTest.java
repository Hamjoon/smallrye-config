package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_22_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap that stores String values
        KeyMap<String> root = new KeyMap<>();

        // 1. Empty key array should return the root itself
        KeyMap<String> rootAgain = root.findOrAdd();
        assertSame("findOrAdd() with no keys should return the same instance", root, rootAgain);

        // 2. Adding a nested key path creates intermediate maps
        KeyMap<String> subMap = root.findOrAdd("a", "b");
        assertNotNull("Sub‑map for path [a, b] should not be null", subMap);

        // Store a value in the deepest map (key "c")
        KeyMap<String> leafC = subMap.findOrAdd("c");
        leafC.setValue("value-c");

        // 3. Re‑retrieving the same path returns the same map instance
        KeyMap<String> subMapAgain = root.findOrAdd("a", "b");
        assertSame("Repeated findOrAdd on the same path should return the same instance", subMap, subMapAgain);
        assertEquals("Stored value should be retrievable via the same sub‑map",
                "value-c", subMapAgain.findOrAdd("c").getValue());

        // 4. A different path yields a different map instance
        KeyMap<String> otherMap = root.findOrAdd("x");
        assertNotSame("Different key path should produce a different sub‑map", subMap, otherMap);
        assertNull("New sub‑map should not contain values from other paths",
                otherMap.findOrAdd("c").getValue());

        // 5. Adding a deeper path under an existing branch works correctly
        KeyMap<String> deeperMap = root.findOrAdd("a", "b", "d");
        assertNotNull("Deeper sub‑map should be created", deeperMap);

        // Store a value in the deeper leaf (key "e")
        KeyMap<String> leafE = deeperMap.findOrAdd("e");
        leafE.setValue("value-e");

        // Verify that the deeper map is distinct from the previous sub‑map
        assertNotSame("Deeper map should be a distinct instance", subMap, deeperMap);
        assertEquals("Value in deeper map should be stored correctly",
                "value-e", leafE.getValue());

        // Ensure the original sub‑map does not contain the deeper key
        assertNull("Original sub‑map should not contain keys from deeper map",
                subMap.findOrAdd("e").getValue());
    }
}
