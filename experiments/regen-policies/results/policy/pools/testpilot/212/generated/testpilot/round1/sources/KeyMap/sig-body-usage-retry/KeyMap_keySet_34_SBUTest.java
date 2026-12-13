package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import java.util.HashSet;
import java.util.Arrays;

/**
 * Test that the {@code keySet()} implementation of {@link KeyMap} correctly returns
 * all flattened keys that have been added via {@code putValue(...)}.
 */
public class KeyMap_keySet_34_SBUTest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a mix of simple, nested and indexed keys
        KeyMap<String> map = new KeyMap<>();
        map.putValue("foo", "root");
        map.putValue("foo.bar", "nested");
        map.putValue("foo[0].baz", "indexed");

        // Retrieve the key set produced by the overridden keySet() implementation
        Set<String> actualKeys = map.keySet();

        // Expected keys: the root key, the nested key and the indexed key
        Set<String> expectedKeys = new HashSet<>(Arrays.asList(
                "foo",
                "foo.bar",
                "foo[0].baz"
        ));

        // Verify that the key set contains exactly the expected entries
        assertEquals("KeySet should contain all flattened keys", expectedKeys, actualKeys);
    }
}
