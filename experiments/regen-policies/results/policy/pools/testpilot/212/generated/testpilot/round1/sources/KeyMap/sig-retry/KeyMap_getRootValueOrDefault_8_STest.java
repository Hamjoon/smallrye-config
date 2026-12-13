package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValueOrDefault_8_STest {

    @Test
    public void testGetRootValueOrDefault() {
        // Create a KeyMap instance for String values
        KeyMap<String> map = new KeyMap<>();

        // 1. When the root key (empty string) is present, the method should return its value.
        // Use the dedicated API for setting the root value.
        map.putRootValue("rootValue");
        String resultWithRoot = map.getRootValueOrDefault("defaultValue");
        assertEquals("rootValue", resultWithRoot);

        // 2. When the root key is removed, the method should fall back to the supplied default.
        // Use the dedicated API for removing the root value.
        map.removeRootValue();
        String resultWithoutRoot = map.getRootValueOrDefault("defaultValue");
        assertEquals("defaultValue", resultWithoutRoot);
    }
}
