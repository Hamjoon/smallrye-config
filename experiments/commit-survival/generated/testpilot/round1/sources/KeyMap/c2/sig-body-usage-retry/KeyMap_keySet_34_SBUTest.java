package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;
import java.util.HashSet;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SBUTest {

    @Test
    public void testKeySet() {
        // Create a KeyMap and populate it with a mixture of simple, dotted and indexed keys.
        KeyMap<String, String> map = new KeyMap<>();
        map.put("a", "valueA");               // simple root key
        map.put("b.c", "valueC");             // dotted child key
        map.put("b.d[0]", "value0");          // indexed child key
        map.put("b.d[1]", "value1");          // another indexed child key

        // Expected set of fully‑qualified keys as produced by the overridden keySet() implementation.
        Set<String> expected = new HashSet<>();
        expected.add("a");
        expected.add("b.c");
        expected.add("b.d[0]");
        expected.add("b.d[1]");

        // Retrieve the actual key set from the KeyMap.
        Set<String> actual = map.keySet();

        // Verify that the actual set contains exactly the expected keys, regardless of order.
        assertThat(actual, Matchers.containsInAnyOrder(
                "a",
                "b.c",
                "b.d[0]",
                "b.d[1]"
        ));

        // Additionally assert that the sizes match and the sets are equal.
        assertEquals("Key set size should match expected size", expected.size(), actual.size());
        assertEquals("Key set contents should match expected set", expected, actual);
    }
}
