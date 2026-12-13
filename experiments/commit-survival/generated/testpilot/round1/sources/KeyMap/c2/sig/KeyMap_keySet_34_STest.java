package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class KeyMap_keySet_34_STest {

    @Test
    public void testKeySet() {
        // Arrange: create a KeyMap and populate it with a few entries
        KeyMap map = new KeyMap();
        map.put("simple", "value1");
        map.put("nested.key", "value2");
        map.put("another.nested.key", "value3");

        // Act: retrieve the key set
        Set<String> keys = map.keySet();

        // Assert: the key set contains exactly the keys that were put into the map
        assertThat("Key set size should be 3", keys, hasSize(3));
        assertThat("Key set should contain all expected keys",
                keys, containsInAnyOrder("simple", "nested.key", "another.nested.key"));

        // Additional sanity checks
        assertTrue("Key set should report containing an existing key", keys.contains("simple"));
        assertFalse("Key set should not contain a non‑existent key", keys.contains("missing"));
    }
}
