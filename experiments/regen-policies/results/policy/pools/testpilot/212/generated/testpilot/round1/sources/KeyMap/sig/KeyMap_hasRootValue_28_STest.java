package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap keyMap = new KeyMap();

        // Populate the map with a simple key and a hierarchical key
        keyMap.put("simple", "value1");
        keyMap.put("parent.child", "value2");

        // Positive cases – the exact key paths should be reported as having a root value
        assertTrue("simple key should have a root value",
                keyMap.hasRootValue(Collections.singletonList("simple")));

        assertTrue("parent.child key should have a root value",
                keyMap.hasRootValue(Arrays.asList("parent", "child")));

        // Negative cases – keys that were never added must return false
        assertFalse("non‑existent top‑level key should not have a root value",
                keyMap.hasRootValue(Collections.singletonList("missing")));

        assertFalse("non‑existent nested key should not have a root value",
                keyMap.hasRootValue(Arrays.asList("parent", "missingChild")));

        // Edge case – an empty iterable should never be considered a root value
        assertFalse("empty iterable should not have a root value",
                keyMap.hasRootValue(Collections.emptyList()));
    }
}
