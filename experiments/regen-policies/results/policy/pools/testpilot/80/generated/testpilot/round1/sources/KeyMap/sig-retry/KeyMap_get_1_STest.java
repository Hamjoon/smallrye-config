package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.is;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#get(String, int, int)}.
 */
public class KeyMap_get_1_STest {

    @Test
    public void testGet() {
        // Create a KeyMap and populate it with a few entries.
        // Use Object as the generic type because the current KeyMap implementation
        // expects values of type KeyMap<V> when V is a KeyMap itself.
        // Storing plain strings works when the generic type is Object.
        KeyMap<Object> map = new KeyMap<>();
        map.put("database.url", "jdbc:h2:mem:test");
        map.put("database.user", "sa");
        map.put("server.port", "8080");

        // Full‑key lookup using the (String, int, int) overload.
        String key1 = "database.url";
        assertThat((String) map.get(key1, 0, key1.length()), is("jdbc:h2:mem:test"));

        // Sub‑key lookup – the method should treat the substring as the key.
        // Here we look up "database.user" by passing the whole string and the correct offset/len.
        String key2 = "database.user";
        assertThat((String) map.get(key2, 0, key2.length()), is("sa"));

        // Verify that a different offset/length that does not correspond to a stored key returns null
        // e.g. using only the prefix "database" (which was never stored as a key).
        assertNull(map.get(key1, 0, "database".length()));

        // Verify that an out‑of‑range offset/length throws an IndexOutOfBoundsException.
        try {
            map.get(key1, -1, 5);
            fail("Expected IndexOutOfBoundsException for negative offset");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }

        try {
            map.get(key1, 0, key1.length() + 1);
            fail("Expected IndexOutOfBoundsException for length beyond string end");
        } catch (IndexOutOfBoundsException expected) {
            // expected
        }
    }
}
