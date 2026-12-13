package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // By default there is no root value – it should be null
        assertNull("Root value should be null when no entry is added", map.getRootValue());

        // Set the root entry using the dedicated API (setRootValue)
        map.setRootValue("rootValue");

        // Now getRootValue must return the value we just stored
        assertEquals("Root value should be the one stored under the empty key",
                "rootValue", map.getRootValue());

        // Adding other (non‑root) entries must not affect the root value.
        // We create sub‑maps for the keys and set their own root values.
        map.computeIfAbsent("some.key", k -> new KeyMap<>()).setRootValue("someValue");
        map.computeIfAbsent("another.key.sub", k -> new KeyMap<>()).setRootValue("anotherValue");

        // The root value should remain unchanged
        assertEquals("Root value should stay the same after adding other keys",
                "rootValue", map.getRootValue());

        // Overwrite the root entry and verify the new value is returned
        map.setRootValue("newRoot");
        assertEquals("Root value should reflect the overwritten entry",
                "newRoot", map.getRootValue());
    }
}
