package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a KeyMap that maps a key to another KeyMap (the stored value type)
        KeyMap<KeyMap<String>> map = new KeyMap<>();

        String key = "targetKey";

        // The value we store is a nested KeyMap – its actual contents are irrelevant for this test
        KeyMap<String> expectedValue = new KeyMap<>();
        expectedValue.put("dummy", "foundValue");

        // Store the nested map under the simple key
        map.put(key, expectedValue);

        // Build a longer string that contains the key as a substring
        String prefix = "prefix_";
        String suffix = "_suffix";
        String container = prefix + key + suffix; // "prefix_targetKey_suffix"

        // Offsets that point exactly to the embedded key
        int offs = prefix.length(); // start of the embedded key
        int len = key.length();     // length of the embedded key

        // Retrieve the value using the substring‑based get method
        KeyMap<String> actualValue = map.get(container, offs, len);

        // Verify that the retrieved instance is the same one that was stored
        assertSame("The value obtained via get(String, offs, len) should match the value stored under the key",
                   expectedValue, actualValue);
    }
}
