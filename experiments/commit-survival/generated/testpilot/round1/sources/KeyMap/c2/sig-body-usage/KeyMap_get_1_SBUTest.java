package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.fail;

/**
 * Tests for {@link KeyMap#get(String, int, int)}.
 */
public class KeyMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Create a KeyMap and populate it with a couple of hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("server.host", "localhost");
        map.put("server.port", "8080");

        // Retrieve the sub‑map using the full key
        KeyMap<String> subFull = map.get("server");

        // Retrieve the same sub‑map using the offset‑based overload.
        // The substring of "serverXYZ" from 0 (inclusive) to 6 (exclusive) is "server".
        String keyWithSuffix = "serverXYZ";
        KeyMap<String> subOffset = map.get(keyWithSuffix, 0, 6);

        // The two calls must return the same sub‑map instance (or at least an equal one)
        assertSame("Sub‑maps obtained via the full key and via the offset overload must be the same instance",
                subFull, subOffset);

        // Verify that the sub‑map contains the expected entries.
        // The sub‑map itself behaves like a normal map for the remaining part of the key.
        assertEquals("localhost", subOffset.get("host"));
        assertEquals("8080", subOffset.get("port"));

        // Verify that an illegal offset/length combination propagates the StringIndexOutOfBoundsException
        try {
            map.get("abc", 0, 5); // length 5 exceeds the source string length (3)
            fail("Expected StringIndexOutOfBoundsException due to invalid offset/length");
        } catch (StringIndexOutOfBoundsException expected) {
            // expected – test passes
        }
    }
}
