package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class KeyMap_keySet_34_SUTest {

    @Test
    public void testKeySet() {
        // Create a fresh KeyMap and populate it with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("first", "1");
        map.put("second", "2");

        // Retrieve the key set and verify its basic properties
        Set<String> keys = map.keySet();
        assertNotNull("keySet() should never return null", keys);
        assertEquals("Initial size of key set should match number of entries", 2, keys.size());
        assertTrue("Key set should contain 'first'", keys.contains("first"));
        assertTrue("Key set should contain 'second'", keys.contains("second"));

        // Add another entry and verify that the same key set view reflects the change
        map.put("third", "3");
        assertEquals("Key set should reflect newly added keys", 3, keys.size());
        assertTrue("Key set should now contain 'third'", keys.contains("third"));

        // Remove an entry and verify the view updates accordingly
        map.remove("first");
        assertEquals("Key set should reflect removal of a key", 2, keys.size());
        assertFalse("Key set should no longer contain 'first'", keys.contains("first"));
    }
}
