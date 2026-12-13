package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // By default the root value should be null
        assertNull("Root value should be null when not set", map.getRootValue());

        // Set a root value using the dedicated API
        map.setRootValue("rootValue");

        // Verify that getRootValue now returns the value we set
        assertEquals("Root value should be the one that was set", "rootValue", map.getRootValue());

        // Adding a non‑root entry must not change the root value.
        // The put method expects a nested KeyMap as the value, so we add an empty child map.
        map.put("some.key", new KeyMap<String>());

        assertEquals("Root value must remain unchanged after adding other keys",
                "rootValue", map.getRootValue());

        // Overwrite the root value and verify the change is reflected
        map.setRootValue("newRoot");
        assertEquals("Root value should reflect the overwritten value", "newRoot", map.getRootValue());
    }
}
