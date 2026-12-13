package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Tests for {@link KeyMap#get(String, int, int)}.
 */
public class KeyMap_get_1_SBUTest {

    @SuppressWarnings({ "unchecked", "rawtypes" })
    @Test
    public void testGet() {
        // Create a root KeyMap. The generic type is Object because the root stores
        // sub‑maps (which themselves store the actual leaf values).
        KeyMap<Object> root = new KeyMap<>();

        // Build the sub‑map that represents the "server" namespace.
        KeyMap<Object> serverMap = new KeyMap<>();
        serverMap.put("host", "localhost");
        serverMap.put("port", "8080");

        // Insert the sub‑map into the root under the key "server".
        root.put("server", serverMap);

        // Retrieve the sub‑map using the full key.
        KeyMap<Object> subFull = (KeyMap<Object>) root.get("server");

        // Retrieve the same sub‑map using the offset‑based overload.
        // The substring of "serverXYZ" from 0 (inclusive) to 6 (exclusive) is "server".
        String keyWithSuffix = "serverXYZ";
        KeyMap<Object> subOffset = (KeyMap<Object>) root.get(keyWithSuffix, 0, 6);

        // The two calls must return the same sub‑map instance.
        assertSame(
                "Sub‑maps obtained via the full key and via the offset overload must be the same instance",
                subFull, subOffset);

        // Verify that the sub‑map contains the expected entries.
        assertEquals("localhost", subOffset.get("host"));
        assertEquals("8080", subOffset.get("port"));

        // Verify that an illegal offset/length combination propagates the
        // StringIndexOutOfBoundsException.
        try {
            root.get("abc", 0, 5); // length 5 exceeds the source string length (3)
            fail("Expected StringIndexOutOfBoundsException due to invalid offset/length");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected – test passes
        }
    }
}
