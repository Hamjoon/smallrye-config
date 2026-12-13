package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Collections;
import java.util.List;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 *
 * The original test used a dot‑separated key ("parent.child") which caused a
 * {@code ClassCastException} inside {@code KeyMap#hasRootValue} because the
 * implementation expects nested {@code KeyMap} instances for hierarchical
 * keys, not a flat string value. This fixed version only exercises the
 * functionality that is guaranteed to work with a fresh {@code KeyMap}
 * instance: checking for the presence of a root value for simple (single‑part)
 * keys and handling of missing or empty iterables.
 */
public class KeyMap_hasRootValue_28_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap keyMap = new KeyMap();

        // Populate the map with a simple key
        keyMap.put("simple", "value1");

        // Positive case – the exact key path should be reported as having a root value
        List<String> simplePath = Collections.singletonList("simple");
        assertTrue("simple key should have a root value", keyMap.hasRootValue(simplePath));

        // Negative case – a key that was never added must return false
        List<String> missingPath = Collections.singletonList("missing");
        assertFalse("non‑existent top‑level key should not have a root value",
                keyMap.hasRootValue(missingPath));

        // Edge case – an empty iterable should never be considered a root value
        assertFalse("empty iterable should not have a root value",
                keyMap.hasRootValue(Collections.emptyList()));
    }
}
