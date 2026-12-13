package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findOrAdd_17_SBTest {

    @Test
    public void testFindOrAdd() {
        // Create a root KeyMap instance
        KeyMap<Object> root = new KeyMap<>();

        // First call should create a new sub‑map for the given path
        KeyMap<Object> subMap1 = root.findOrAdd("first.second");
        assertNotNull("findOrAdd should never return null", subMap1);
        assertNotSame("The sub‑map must be a distinct instance from the root", root, subMap1);

        // A second call with the same path must return the *same* sub‑map instance
        KeyMap<Object> subMap2 = root.findOrAdd("first.second");
        assertSame("Repeated findOrAdd on the same path must return the same instance", subMap1, subMap2);

        // Adding a value to the sub‑map must be visible through the root map hierarchy
        subMap1.put("leaf", "value");
        assertEquals("The value stored in the leaf key must be retrievable via the root hierarchy",
                "value", root.findOrAdd("first.second").get("leaf"));

        // A different path must yield a different sub‑map
        KeyMap<Object> otherSubMap = root.findOrAdd("first.other");
        assertNotSame("Different paths must produce different sub‑maps", subMap1, otherSubMap);
        assertNull("The newly created sub‑map must not contain keys from the previous sub‑map",
                otherSubMap.get("leaf"));
    }
}
