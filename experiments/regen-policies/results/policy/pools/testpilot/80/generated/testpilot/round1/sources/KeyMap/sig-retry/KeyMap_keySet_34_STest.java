package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_STest {

    @Test
    public void testKeySet() {
        // Use a raw KeyMap to avoid generic‑type mismatches – the values stored are themselves
        // KeyMap instances (the actual value type is irrelevant for the keySet behaviour we are testing).
        @SuppressWarnings("rawtypes")
        KeyMap map = new KeyMap();
        map.put("simple", new KeyMap());
        map.put("nested.key", new KeyMap());
        map.put("another", new KeyMap());

        // Retrieve the key set
        @SuppressWarnings("unchecked")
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

        // Adding a new key via the key set is not supported (standard Map.keySet behaviour)
        try {
            keys.add("new.key");
            fail("Adding a key via the key set should throw UnsupportedOperationException");
        } catch (UnsupportedOperationException expected) {
            // expected
        }

        // Add a new entry via the map itself and verify the key set reflects it
        map.put("new.key", new KeyMap());
        assertTrue("Map should now contain the newly added key", map.containsKey("new.key"));
        assertTrue("Key set should now contain the newly added key", keys.contains("new.key"));
        assertEquals("Key set size should reflect the addition", 3, keys.size());

        // Verify that the values associated with the remaining keys are non‑null
        assertNotNull("Value for 'nested.key' should be present", map.get("nested.key"));
        assertNotNull("Value for 'another' should be present", map.get("another"));
        assertNull("Value for 'simple' should be null after removal", map.get("simple"));
    }
}
