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
        // Create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("first", "1");
        map.put("second", "2");
        map.put("third", "3");

        // Retrieve the key set
        Set<String> keys = map.keySet();

        // The key set should contain exactly the inserted keys, order independent
        assertThat(keys, Matchers.containsInAnyOrder("first", "second", "third"));
        assertEquals(3, keys.size());

        // Verify that the key set is a live view: removing an entry updates the set
        map.remove("second");
        assertFalse(keys.contains("second"));
        assertTrue(keys.contains("first"));
        assertTrue(keys.contains("third"));
        assertEquals(2, keys.size());

        // Adding a new entry should also be reflected in the key set
        map.put("fourth", "4");
        assertTrue(keys.contains("fourth"));
        assertEquals(3, keys.size());

        // Ensure that the key set does not allow null keys (behaviour of the underlying map)
        try {
            map.put(null, "nullValue");
            fail("Expected NullPointerException when inserting null key");
        } catch (NullPointerException | IllegalArgumentException expected) {
            // Expected exception
        }
    }
}
