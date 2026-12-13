package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_STest {

    /**
     * Helper that creates a {@link KeyMap} key from a dot‑separated string.
     *
     * @param key the textual representation of the key
     * @return a {@code KeyMap<String>} instance representing the key
     */
    private static KeyMap<String> km(String key) {
        // {@code KeyMap.of} creates a hierarchical key instance.
        return KeyMap.of(key);
    }

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put(km("simple"), "value1");
        map.put(km("nested.key"), "value2");
        map.put(km("another.nested.key"), "value3");

        // Retrieve the key set view
        Set<KeyMap<String>> keySet = map.keySet();

        // Basic non‑null and size checks
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet size should match map size", 3, keySet.size());

        // Verify that all expected keys are present
        assertTrue("keySet should contain 'simple'", keySet.contains(km("simple")));
        assertTrue("keySet should contain 'nested.key'", keySet.contains(km("nested.key")));
        assertTrue("keySet should contain 'another.nested.key'",
                keySet.contains(km("another.nested.key")));

        // Adding a new entry to the map must be reflected in the key set view
        map.put(km("new.entry"), "value4");
        assertTrue("keySet should reflect newly added key", keySet.contains(km("new.entry")));
        assertEquals("keySet size should increase after map put", 4, keySet.size());

        // Removing a key via the key set view must remove it from the map as well
        boolean removed = keySet.remove(km("simple"));
        assertTrue("keySet.remove should return true for existing key", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey(km("simple")));
        assertEquals("keySet size should decrease after removal", 3, keySet.size());

        // Ensure that the remaining keys are still present
        assertTrue(keySet.contains(km("nested.key")));
        assertTrue(keySet.contains(km("another.nested.key")));
        assertTrue(keySet.contains(km("new.entry")));
    }
}
