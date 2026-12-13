package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.Key;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_SBTest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap and verify that the root value is null
        KeyMap<String> map = new KeyMap<>();
        assertNull("Root value should be null when not set", map.getRootValue());

        // Insert a value for the root key (empty string) and verify it is returned
        Key rootKey = Key.create("");
        map.put(rootKey, "rootValue");
        assertEquals("Root value should be the one associated with the empty key",
                "rootValue", map.getRootValue());

        // Overwrite the root value and verify the new value is returned
        map.put(rootKey, "newRootValue");
        assertEquals("Root value should reflect the latest value for the empty key",
                "newRootValue", map.getRootValue());
    }
}
