package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SUTest {

    @Test
    public void testGet() {
        // Prepare a KeyMap with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "valueFoo");
        map.put("bar", "valueBar");
        map.put("baz.qux", "valueBazQux");

        // 1. Full‑key lookup using offset/length that covers the whole key
        assertEquals("valueFoo", map.get("foo", 0, 3));

        // 2. Sub‑string lookup: the key "foobar" with offset 3, length 3 yields "bar"
        assertEquals("valueBar", map.get("foobar", 3, 3));

        // 3. Sub‑string lookup inside a longer key
        //    "prefix.baz.qux.suffix" → offset 7, length 7 → "baz.qux"
        assertEquals("valueBazQux", map.get("prefix.baz.qux.suffix", 7, 7));

        // 4. Non‑existent sub‑string should return null
        assertNull(map.get("nonexistent", 0, 3));

        // 5. Out‑of‑bounds offset/length must throw IndexOutOfBoundsException
        try {
            map.get("foo", 0, 10);
            fail("Expected IndexOutOfBoundsException for out‑of‑range length");
        } catch (IndexOutOfBoundsException expected) {
            // expected exception
        }
    }
}
