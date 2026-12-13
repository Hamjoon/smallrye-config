package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#keySet()}.
 */
public class KeyMap_keySet_34_SBTest {

    @Test
    public void testKeySet() {
        // Use Object as the generic type so that we can store both nested KeyMaps and leaf values.
        KeyMap<Object> root = new KeyMap<>();
        KeyMap<Object> child = new KeyMap<>();

        // Populate the child map with a key that starts with '[' to trigger the special concatenation rule
        child.put("[0]", "zero");

        // Put the child map under the key "parent" in the root map
        root.put("parent", child);

        // Add a simple root‑level entry to verify that normal keys are also returned
        root.put("simple", "value");

        // Invoke the method under test
        Set<String> result = root.keySet();

        // Expected keys:
        //  - "parent[0]"  (concatenated because child key starts with '[')
        //  - "simple"     (root value)
        assertThat(result, Matchers.containsInAnyOrder("parent[0]", "simple"));
        assertEquals(2, result.size());
    }
}
