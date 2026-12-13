package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SUTest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");
        map.put("gamma", "3");

        // Obtain the key set view
        Set<String> keySet = map.keySet();

        // Verify the initial size and contents
        assertEquals("Initial key set size should be 3", 3, keySet.size());
        assertThat("Key set should contain exactly the inserted keys",
                keySet, Matchers.containsInAnyOrder("alpha", "beta", "gamma"));

        // Adding a new entry to the map must be reflected in the key set
        map.put("delta", "4");
        assertEquals("Key set size should grow to 4 after adding an entry", 4, keySet.size());
        assertTrue("Key set should contain the newly added key", keySet.contains("delta"));

        // Removing an entry from the map must be reflected in the key set
        map.remove("beta");
        assertEquals("Key set size should shrink to 3 after removal", 3, keySet.size());
        assertFalse("Key set should no longer contain the removed key", keySet.contains("beta"));
    }
}
