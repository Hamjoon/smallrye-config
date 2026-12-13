package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests the {@code KeyMap#putAll(Map<? extends String, ? extends V>)} implementation.
 * The test verifies that {@code putAll} works correctly when the supplied map is
 * a regular {@code Map} as well as when it is a {@code KeyMap}.
 */
public class KeyMap_putAll_33_SBTest {

    @Test
    public void testPutAllWithRegularMap() {
        // --------------------------------------------------------------
        // 1. Pass a regular Map – the overload for KeyMap must NOT be used.
        // --------------------------------------------------------------
        KeyMap<String> target = new KeyMap<>();

        // Build a simple inner KeyMap that will be the value in the map.
        KeyMap<String> inner = new KeyMap<>();
        inner.put("innerKey", new KeyMap<>()); // value is another (empty) KeyMap

        // Regular HashMap (not a KeyMap)
        Map<String, KeyMap<String>> regularMap = new HashMap<>();
        regularMap.put("regularEntry", inner);

        // Invoke the method under test
        target.putAll(regularMap);

        // Verify that the entry was correctly added via the default implementation
        assertTrue("Entry from regular Map must be present after putAll",
                target.containsKey("regularEntry"));
        assertSame("Stored value must be the same inner KeyMap instance",
                inner, target.get("regularEntry"));
    }

    @Test
    public void testPutAllWithKeyMap() {
        // --------------------------------------------------------------
        // 2. Pass a KeyMap – the overload for KeyMap must be used.
        // --------------------------------------------------------------
        KeyMap<String> target = new KeyMap<>();

        // Build another inner KeyMap for the second scenario
        KeyMap<String> inner2 = new KeyMap<>();
        inner2.put("innerKey2", new KeyMap<>());

        // Create a KeyMap that will be supplied as the argument
        KeyMap<String> argumentKeyMap = new KeyMap<>();
        argumentKeyMap.put("keyMapEntry", inner2);

        // Invoke the method under test with a KeyMap argument
        target.putAll(argumentKeyMap);

        // Verify that the entry was added
        assertTrue("Entry from KeyMap argument must be present after putAll",
                target.containsKey("keyMapEntry"));
        assertSame("Stored value must be the same inner KeyMap instance",
                inner2, target.get("keyMapEntry"));
    }
}
