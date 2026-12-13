package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_SBTest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap and verify that the root value is null
        KeyMap<String> map = new KeyMap<>();
        assertNull("Root value should be null when no root entry is present", map.getRootValue());

        // Insert a value for the root key (the empty string represents the root)
        map.put("", "rootValue");

        // Now getRootValue should return the value we just stored
        assertEquals("Root value should be the one stored under the empty key",
                "rootValue", map.getRootValue());

        // Overwrite the root value and verify the new value is returned
        map.put("", "newRoot");
        assertEquals("Root value should reflect the latest value stored under the empty key",
                "newRoot", map.getRootValue());
    }
}
