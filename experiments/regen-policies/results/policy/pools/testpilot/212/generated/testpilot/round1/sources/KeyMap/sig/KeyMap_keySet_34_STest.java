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
        map.put("another.nested.key", "value3");

        // Retrieve the key set view
        Set<String> keySet = map.keySet();

        // Basic non‑null and size checks
        assertNotNull("keySet should not be null", keySet);
        assertEquals("keySet size should match map size", 3, keySet.size());

        // Verify that all expected keys are present
        assertTrue("keySet should contain 'simple'", keySet.contains("simple"));
        assertTrue("keySet should contain 'nested.key'", keySet.contains("nested.key"));
        assertTrue("keySet should contain 'another.nested.key'", keySet.contains("another.nested.key"));

        // Adding a new entry to the map must be reflected in the key set view
        map.put("new.entry", "value4");
        assertTrue("keySet should reflect newly added key", keySet.contains("new.entry"));
        assertEquals("keySet size should increase after map put", 4, keySet.size());

        // Removing a key via the key set view must remove it from the map as well
        boolean removed = keySet.remove("simple");
        assertTrue("keySet.remove should return true for existing key", removed);
        assertFalse("Map should no longer contain the removed key", map.containsKey("simple"));
        assertEquals("keySet size should decrease after removal", 3, keySet.size());

        // Ensure that the remaining keys are still present
        assertTrue(keySet.contains("nested.key"));
        assertTrue(keySet.contains("another.nested.key"));
        assertTrue(keySet.contains("new.entry"));
    }
}
