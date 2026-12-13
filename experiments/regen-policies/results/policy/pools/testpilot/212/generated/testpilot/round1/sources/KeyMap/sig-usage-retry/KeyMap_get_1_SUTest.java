package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SUTest {

    @Test
    public void testGet() {
        // Prepare a KeyMap with a few entries.
        // The `put` method expects a *key* of type KeyMap<V>, therefore we build the
        // key objects with the static factory method `KeyMap.of(...)`.
        KeyMap<String> map = new KeyMap<>();
        map.put(KeyMap.of("server.port"), "8080");
        map.put(KeyMap.of("server.host"), "localhost");
        map.put(KeyMap.of("app.name"), "demo");

        // 1. Retrieve a value using the full key (offset 0, full length)
        assertEquals("8080",
                map.get("server.port", 0, "server.port".length()));

        // 2. Retrieve another value using the full key but with an explicit length argument
        assertEquals("localhost",
                map.get("server.host", 0, 11)); // "server.host".length() == 11

        // 3. Request a key that is only a suffix of a stored key – should return null
        //    Here we ask for the substring "port" (offset 7, length 4) which is not a top‑level key.
        assertNull(map.get("server.port", 7, 4));

        // 4. Request a key that does not exist at all – also returns null
        assertNull(map.get("non.existent", 0, "non.existent".length()));

        // 5. Verify that an illegal offset/length combination throws IndexOutOfBoundsException
        try {
            map.get("server.port", 0, 100); // length exceeds the string size
            fail("Expected IndexOutOfBoundsException for out‑of‑range length");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }

        // 6. Verify that a negative offset also triggers IndexOutOfBoundsException
        try {
            map.get("server.port", -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected path
        }
    }
}
