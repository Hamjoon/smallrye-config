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
        // create a fresh KeyMap and populate it
        KeyMap<String, String> map = new KeyMap<>();
        map.put("alpha", "1");
        map.put("beta", "2");

        // obtain the key set view
        Set<String> keySet = map.keySet();

        // the key set must contain exactly the keys we added
        assertThat(keySet, Matchers.containsInAnyOrder("alpha", "beta"));
        assertEquals(2, keySet.size());

        // adding a new entry to the map must be reflected in the key set
        map.put("gamma", "3");
        assertTrue(keySet.contains("gamma"));
        assertEquals(3, keySet.size());

        // removing a key from the map must also disappear from the key set
        map.remove("beta");
        assertFalse(keySet.contains("beta"));
        assertEquals(2, keySet.size());

        // the key set should never be null
        assertNotNull(keySet);
    }
}
