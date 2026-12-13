package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap and verify that the root value is initially null
        KeyMap<String> map = new KeyMap<>();
        assertNull("Root value should be null when no root entry is present", map.getRootValue());

        // Insert a root entry using the dedicated API (setRootValue)
        String expectedRoot = "rootValue";
        map.setRootValue(expectedRoot);

        // Verify that getRootValue now returns the value we just stored
        assertEquals("Root value should be the one associated with the empty key",
                expectedRoot, map.getRootValue());

        // Add a non‑root entry (as a child KeyMap) and ensure that the root value is unchanged
        KeyMap<String> child = new KeyMap<>();
        map.put("some.nested.key", child);
        assertEquals("Root value must remain unchanged after adding other entries",
                expectedRoot, map.getRootValue());
    }
}
