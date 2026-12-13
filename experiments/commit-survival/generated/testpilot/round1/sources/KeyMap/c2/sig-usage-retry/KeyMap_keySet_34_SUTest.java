package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

public class KeyMap_keySet_34_SUTest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a few entries.
        // The keys for KeyMap are themselves KeyMap instances (hierarchical keys).
        KeyMap<String> map = new KeyMap<>();

        // Insert entries using hierarchical keys created via KeyMap.of(...)
        map.put(KeyMap.of("first"), "1");
        map.put(KeyMap.of("second"), "2");
        map.put(KeyMap.of("third"), "3");

        // Retrieve the live key set view
        Set<KeyMap<String>> keys = map.keySet();

        // The key set should contain exactly the inserted keys, order independent
        assertThat(keys, Matchers.containsInAnyOrder(
                KeyMap.of("first"),
                KeyMap.of("second"),
                KeyMap.of("third")
        ));
        assertEquals(3, keys.size());

        // Verify that the key set is a live view: removing an entry updates the set
        map.remove(KeyMap.of("second"));
        assertFalse(keys.contains(KeyMap.of("second")));
        assertTrue(keys.contains(KeyMap.of("first")));
        assertTrue(keys.contains(KeyMap.of("third")));
        assertEquals(2, keys.size());

        // Adding a new entry should also be reflected in the key set
        map.put(KeyMap.of("fourth"), "4");
        assertTrue(keys.contains(KeyMap.of("fourth")));
        assertEquals(3, keys.size());

        // Ensure that the key set does not allow null keys (behaviour of the underlying map)
        try {
            map.put(null, "nullValue");
            fail("Expected NullPointerException or IllegalArgumentException when inserting null key");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected exception
        }
    }
}
