package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create an empty KeyMap – it should not have a root value initially
        KeyMap<String, String> map = new KeyMap<>();
        assertFalse("Empty map must report no root value", map.hasRootValue());

        // Insert a value for the empty key (the root) and verify the method now returns true
        map.put("", "rootValue");
        assertTrue("Map with a root entry must report a root value", map.hasRootValue());

        // Remove the root entry and ensure the method goes back to false
        map.remove("");
        assertFalse("After removing the root entry the map must report no root value", map.hasRootValue());
    }
}
