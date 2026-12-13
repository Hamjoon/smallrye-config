package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SUTest {

    @Test
    public void testGet() {
        // Prepare a KeyMap with a few entries
        KeyMap<String> map = new KeyMap<>();

        // The current KeyMap implementation expects a KeyMap instance as the key,
        // not a raw String.  Use the static factory method `KeyMap.of` to create
        // the appropriate key objects.
        map.put(KeyMap.of("foo.bar"), "foobar");
        map.put(KeyMap.of("bar"), "barvalue");
        map.put(KeyMap.of("alpha.beta.gamma"), "alphabeta");

        // 1. Full key – offset 0, length equal to the whole key length
        assertEquals("foobar", map.get("foo.bar", 0, "foo.bar".length()));

        // 2. Sub‑key extraction – the substring "bar" inside "foo.bar"
        //    "foo.bar" -> indexes: 0 f,1 o,2 o,3 .,4 b,5 a,6 r
        //    offset 4, length 3 yields "bar"
        assertEquals("barvalue", map.get("foo.bar", 4, 3));

        // 3. Sub‑key extraction from a deeper key – the substring "beta"
        //    "alpha.beta.gamma" -> offset 6, length 4 yields "beta"
        assertEquals("alphabeta", map.get("alpha.beta.gamma", 6, 4));

        // 4. Request a key that does not exist – should return null
        assertNull(map.get("foo.bar", 0, 3)); // "foo" is not a stored key

        // 5. Edge case: offset at the end of the string with length 0 – should return null
        assertNull(map.get("foo.bar", "foo.bar".length(), 0));
    }
}
