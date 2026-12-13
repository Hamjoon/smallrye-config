package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#putAll(java.util.Map)}.
 */
public class KeyMap_putAll_33_STest {

    @Test
    public void testPutAll() {
        // Create a root KeyMap and put a simple leaf entry
        KeyMap<Object> root = new KeyMap<>();
        root.put("leafKey", "leafValue");

        // Create a sub‑map that will be merged into the root under the key "sub"
        KeyMap<Object> subMap = new KeyMap<>();
        subMap.put("innerKey", "innerValue");

        // Prepare the map argument for putAll – each value is itself a KeyMap
        Map<String, KeyMap<Object>> toMerge = new HashMap<>();
        toMerge.put("sub", subMap);

        // Perform the merge
        root.putAll(toMerge);

        // Verify that the original leaf entry is still present
        assertEquals("leafValue", root.get("leafKey"));

        // Verify that the sub‑map entry exists and is of the expected type
        Object merged = root.get("sub");
        assertNotNull("Merged sub‑map should not be null", merged);
        assertTrue("Merged value should be a KeyMap", merged instanceof KeyMap);

        @SuppressWarnings("unchecked")
        KeyMap<Object> mergedSubMap = (KeyMap<Object>) merged;

        // Verify that the inner entry of the sub‑map is correctly merged
        assertEquals("innerValue", mergedSubMap.get("innerKey"));

        // The root map should now contain exactly two top‑level keys
        assertEquals(2, root.size());
    }
}
