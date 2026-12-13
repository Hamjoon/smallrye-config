package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // By default there is no root value – it should be null
        assertNull("Root value should be null when no entry is added", map.getRootValue());

        // Add a root entry using an empty string as the key
        map.put("", "rootValue");

        // Now getRootValue must return the value we just stored
        assertEquals("Root value should be the one stored under the empty key",
                "rootValue", map.getRootValue());

        // Adding other (non‑root) entries must not affect the root value
        map.put("some.key", "someValue");
        map.put("another.key.sub", "anotherValue");

        // The root value should remain unchanged
        assertEquals("Root value should stay the same after adding other keys",
                "rootValue", map.getRootValue());

        // Overwrite the root entry and verify the new value is returned
        map.put("", "newRoot");
        assertEquals("Root value should reflect the overwritten entry",
                "newRoot", map.getRootValue());
    }
}
