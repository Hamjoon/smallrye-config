package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValueOrDefault_8_STest {

    @Test
    public void testGetRootValueOrDefault() {
        // Create an empty KeyMap and verify that the supplied default is returned
        KeyMap<String> map = new KeyMap<>();
        String defaultValue = "default";
        assertEquals("When no root entry exists the default should be returned",
                defaultValue, map.getRootValueOrDefault(defaultValue));

        // Add a root entry (the empty string is the canonical root key) and verify it is returned
        map.putValue("", "rootValue");
        assertEquals("When a root entry exists its value should be returned",
                "rootValue", map.getRootValueOrDefault(defaultValue));

        // Ensure that other (non‑root) entries do not affect the root lookup
        map.putValue("some.key", "someValue");
        assertEquals("Root lookup must still return the root value even if other keys are present",
                "rootValue", map.getRootValueOrDefault(defaultValue));

        // Finally, replace the root entry with a new value and verify the new value is returned
        map.putValue("", "newRoot");
        assertEquals("After updating the root entry the new value should be returned",
                "newRoot", map.getRootValueOrDefault(defaultValue));
    }
}
