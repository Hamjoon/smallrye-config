package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Fixed test for {@link KeyMap#keySet()}.
 *
 * <p>The original test attempted to store {@code String} values in a {@code KeyMap<String>},
 * but the {@code KeyMap} implementation expects the value type to be another {@code KeyMap}
 * (i.e. {@code KeyMap<V>} stores {@code KeyMap<V>} values).  To keep the test focused on the
 * behaviour of {@code keySet()} we store empty {@code KeyMap<String>} instances as values.
 * The values themselves are irrelevant – only the keys matter for the assertions.</p>
 */
public class KeyMap_keySet_34_STest {

    @Test
    public void testKeySet() {
        // Create a KeyMap instance that stores other KeyMap<String> values
        KeyMap<KeyMap<String>> map = new KeyMap<>();

        // Populate it with a few entries (the values are empty KeyMaps – they are not used)
        map.put("simpleKey", new KeyMap<>());
        map.put("nested.key", new KeyMap<>());

        // Retrieve the key set
        Set<String> keys = map.keySet();

        // Basic assertions on size and content
        assertEquals("Key set should contain exactly 2 keys", 2, keys.size());
        assertTrue("Key set should contain 'simpleKey'", keys.contains("simpleKey"));
        assertTrue("Key set should contain 'nested.key'", keys.contains("nested.key"));

        // Verify that the key set reflects subsequent modifications to the map
        map.put("additional.key", new KeyMap<>());
        assertTrue("Key set should reflect newly added key", keys.contains("additional.key"));
        assertEquals("Key set size should now be 3", 3, keys.size());

        // Verify removal is reflected as well
        map.remove("simpleKey");
        assertFalse("Key set should no longer contain removed key", keys.contains("simpleKey"));
        assertEquals("Key set size should be 2 after removal", 2, keys.size());

        // Ensure the key set is not null and behaves like a normal Set
        assertNotNull("Key set should not be null", keys);
        assertThat("Key set should contain exactly the expected keys",
                keys, Matchers.containsInAnyOrder("nested.key", "additional.key"));
    }
}
