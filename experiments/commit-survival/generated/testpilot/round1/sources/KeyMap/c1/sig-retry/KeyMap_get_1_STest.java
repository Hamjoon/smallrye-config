package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_STest {

    @Test
    public void testGet() {
        // Create a KeyMap and populate it with a few entries.
        // The KeyMap API provides a `putValue` method for inserting leaf values.
        KeyMap<String> map = new KeyMap<>();
        map.putValue("foo", "valueFoo");
        map.putValue("bar", "valueBar");
        map.putValue("foobar", "valueFoobar");

        // 1. Exact match using the whole key (offs = 0, len = key length)
        assertEquals("valueFoo", map.get("foo", 0, 3));
        assertEquals("valueBar", map.get("bar", 0, 3));
        assertEquals("valueFoobar", map.get("foobar", 0, 6));

        // 2. Sub‑string match – retrieve the value for "bar" using an offset/length on a longer key
        //    "foobar".substring(3, 6) == "bar"
        assertEquals("valueBar", map.get("foobar", 3, 3));

        // 3. Sub‑string that does not exist in the map should return null
        //    "foobar".substring(0, 2) == "fo" – we never put a key "fo"
        assertNull(map.get("foobar", 0, 2));

        // 4. Offset/length that points outside the bounds of the supplied string should also yield null
        //    (the implementation guards against IndexOutOfBounds)
        assertNull(map.get("foo", 2, 5)); // start at 'o', request 5 chars – exceeds length
    }
}
