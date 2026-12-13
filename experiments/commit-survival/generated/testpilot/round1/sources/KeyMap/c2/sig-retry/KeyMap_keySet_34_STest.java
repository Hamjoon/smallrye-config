package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.stream.Collectors;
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

        // Act: retrieve the raw key set and convert it to a Set<String>
        // KeyMap.keySet() returns a Set whose element type is not String (it may be
        // a custom type that represents a node in the hierarchical map).  To avoid
        // a ClassCastException when the set's methods try to cast the supplied
        // argument to that internal type, we first obtain the raw set and then
        // map each element to its String representation.
        Set<String> keys = map.keySet()
                              .stream()
                              .map(Object::toString)
                              .collect(Collectors.toSet());

        // Assert: the key set contains exactly the keys that were put into the map
        assertThat("Key set size should be 3", keys, hasSize(3));
        assertThat("Key set should contain all expected keys",
                keys, containsInAnyOrder("simple", "nested.key", "another.nested.key"));

        // Additional sanity checks – now safe because we are working with a Set<String>
        assertTrue("Key set should report containing an existing key", keys.contains("simple"));
        assertFalse("Key set should not contain a non‑existent key", keys.contains("missing"));
    }
}
