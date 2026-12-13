package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code KeyMap#putAll(Map<? extends String, ? extends KeyMap<V>>)} implementation.
 * The method should delegate to the overloaded {@code putAll(KeyMap)} when the supplied
 * map is itself a {@code KeyMap}, otherwise it should fall back to {@code super.putAll}.
 *
 * The test verifies that entries are correctly merged into the target map for both
 * a {@code KeyMap} source and a regular {@code Map} source.
 */
public class KeyMap_putAll_33_SBTest {

    @Test
    public void testPutAll() {
        // --------------------------------------------------------------
        // 1. Source is a KeyMap instance.
        // --------------------------------------------------------------
        // target map that will receive entries
        KeyMap<KeyMap<String>> targetKeyMap = new KeyMap<>();

        // source map that is itself a KeyMap
        KeyMap<KeyMap<String>> sourceKeyMap = new KeyMap<>();
        sourceKeyMap.put("k1", new KeyMap<>()); // value is a KeyMap<String>

        // invoke the method under test
        targetKeyMap.putAll(sourceKeyMap);

        // the entry must be present in the target map
        assertTrue("Target map should contain the entry from the source KeyMap", targetKeyMap.containsKey("k1"));
        assertNotNull("The value associated with 'k1' must not be null", targetKeyMap.get("k1"));

        // --------------------------------------------------------------
        // 2. Source is a regular Map.
        // --------------------------------------------------------------
        Map<String, KeyMap<String>> regularMap = new HashMap<>();
        regularMap.put("k2", new KeyMap<>());

        // invoke the method under test with a non‑KeyMap argument
        targetKeyMap.putAll(regularMap);

        // both entries should now be present
        assertTrue("Target map should still contain the first entry", targetKeyMap.containsKey("k1"));
        assertTrue("Target map should contain the entry from the regular Map", targetKeyMap.containsKey("k2"));
        assertNotNull("The value associated with 'k2' must not be null", targetKeyMap.get("k2"));
    }
}
