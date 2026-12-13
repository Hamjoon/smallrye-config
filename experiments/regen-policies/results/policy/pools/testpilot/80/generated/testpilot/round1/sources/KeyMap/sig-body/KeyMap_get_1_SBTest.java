package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a KeyMap and store a value under a simple key
        KeyMap<String> map = new KeyMap<>();
        String key = "targetKey";
        String expectedValue = "foundValue";
        map.put(key, expectedValue);

        // Build a longer string that contains the key as a substring
        String prefix = "prefix_";
        String suffix = "_suffix";
        String container = prefix + key + suffix; // "prefix_targetKey_suffix"

        // Calculate offset and length that point exactly to the embedded key
        int offs = prefix.length();          // start of the embedded key
        int len = key.length();              // length of the embedded key

        // The get(String, int, int) method should delegate to get(String) using the substring
        String actualValue = map.get(container, offs, len);

        // Verify that the value retrieved via the substring‑based get matches the stored value
        assertEquals("The value obtained via get(String, offs, len) should match the value stored under the key",
                     expectedValue, actualValue);
    }
}
