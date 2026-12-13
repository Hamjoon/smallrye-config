package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_STest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap
        KeyMap<String> map = new KeyMap<>();

        // Initially there is no root value
        assertNull("Root value should be null when not set", map.getRootValue());

        // Set the root value using the empty string as the key
        map.putValue("", "rootValue");
        assertEquals("Root value should be returned after being set", "rootValue", map.getRootValue());

        // Adding a non‑root entry must not affect the root value
        map.putValue("some.key", "someValue");
        assertEquals("Root value should remain unchanged after adding other keys", "rootValue", map.getRootValue());
    }
}
