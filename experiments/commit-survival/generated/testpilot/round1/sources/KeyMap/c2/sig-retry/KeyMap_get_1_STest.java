package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_STest {

    @Test
    public void testGet() {
        // Simple key/value
        KeyMap<String> map = new KeyMap<>();
        // Use the API that stores a leaf value in the map
        map.putValue("bar", "BAR_VALUE");

        // Retrieve using a substring of a longer key
        String longerKey = "foo.bar.baz";
        // "bar" starts at index 4, length 3
        assertEquals("BAR_VALUE", map.get(longerKey, 4, 3));

        // More complex key/value
        map.putValue("my.key", "MYKEY_VALUE");
        String complexKey = "prefix.my.key.suffix";
        // "my.key" starts at index 7, length 6
        assertEquals("MYKEY_VALUE", map.get(complexKey, 7, 6));

        // Exact match using offset/length
        assertEquals("MYKEY_VALUE", map.get("my.key", 0, "my.key".length()));

        // Non‑existent substring should return null
        assertNull(map.get(complexKey, 0, 6)); // "prefix" is not a key in the map
    }
}
