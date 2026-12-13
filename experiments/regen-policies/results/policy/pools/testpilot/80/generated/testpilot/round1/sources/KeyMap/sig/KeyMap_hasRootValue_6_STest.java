package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // By default there is no root value
        assertFalse("Root value should be absent initially", map.hasRootValue());

        // Insert a value for the root key (empty string represents the root)
        map.put("", "rootValue");
        assertTrue("Root value should be present after putting an empty key", map.hasRootValue());

        // Remove the root entry and verify the flag is cleared again
        map.remove("");
        assertFalse("Root value should be absent after removal", map.hasRootValue());
    }
}
