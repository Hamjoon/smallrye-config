package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_STest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("simple", "value1");
        map.put("nested.key", "value2");
        map.put("another", "value3");

        // Retrieve the key set
        Set<String> keys = map.keySet();

        // The key set must contain exactly the keys we added
        assertEquals("Key set size should match number of entries", 3, keys.size());
        assertTrue("Key set should contain 'simple'", keys.contains("simple"));
        assertTrue("Key set should contain 'nested.key'", keys.contains("nested.key"));
        assertTrue("Key set should contain 'another'", keys.contains("another"));

        // The key set is a live view – removing a key from the set must remove it from the map
        boolean removed = keys.remove("simple");
        assertTrue("Removing an existing key should return true", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("simple"));
        assertEquals("Key set size should be updated after removal", 2, keys.size());

        // Adding a new key via the key set should affect the map (standard Map.keySet behaviour)
        boolean added = keys.add("new.key");
        assertTrue("Adding a new key via the key set should succeed", added);
        assertTrue("Map should now contain the newly added key", map.containsKey("new.key"));
        assertEquals("Key set size should reflect the addition", 3, keys.size());

        // Verify that the values associated with the keys are as expected
        assertEquals("value2", map.get("nested.key"));
        assertEquals("value3", map.get("another"));
        assertEquals(null, map.get("simple")); // removed earlier
    }
}
