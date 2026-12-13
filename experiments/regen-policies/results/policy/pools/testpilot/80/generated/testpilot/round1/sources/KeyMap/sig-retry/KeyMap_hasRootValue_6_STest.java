package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // By default there is no root value
        assertFalse("Root value should be absent initially", map.hasRootValue());

        // Insert a value for the root key (null represents the root in KeyMap)
        map.put(null, "rootValue");
        assertTrue("Root value should be present after putting a null key", map.hasRootValue());

        // Remove the root entry and verify the flag is cleared again
        map.remove(null);
        assertFalse("Root value should be absent after removal", map.hasRootValue());
    }
}
