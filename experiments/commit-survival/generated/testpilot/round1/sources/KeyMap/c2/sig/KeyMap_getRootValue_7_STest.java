package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap and verify that the root value is initially null
        KeyMap<String> map = new KeyMap<>();
        assertNull("Root value should be null when no root entry is present", map.getRootValue());

        // Insert a root entry using an empty key (the convention used by KeyMap for the root)
        String expectedRoot = "rootValue";
        map.put("", expectedRoot);

        // Verify that getRootValue now returns the value we just stored
        assertEquals("Root value should be the one associated with the empty key", expectedRoot, map.getRootValue());

        // Add a non‑root entry and ensure that the root value is unchanged
        map.put("some.nested.key", "nestedValue");
        assertEquals("Root value must remain unchanged after adding other entries",
                expectedRoot, map.getRootValue());
    }
}
