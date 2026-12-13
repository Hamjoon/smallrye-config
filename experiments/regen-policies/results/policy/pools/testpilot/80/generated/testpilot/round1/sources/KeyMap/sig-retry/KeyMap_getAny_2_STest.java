package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#getAny()}.
 */
public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // Create an empty KeyMap and verify that getAny() returns null.
        KeyMap<String> emptyMap = new KeyMap<>();
        assertNull("getAny() should return null for an empty map", emptyMap.getAny());

        // Populate the map with a couple of entries.
        KeyMap<String> map = new KeyMap<>();
        map.put(KeyMap.of("first"), "value1");
        map.put(KeyMap.of("second"), "value2");

        // getAny() must return a non‑null key that belongs to the map.
        KeyMap<String> anyKey = map.getAny();
        assertNotNull("getAny() should not return null when the map contains entries", anyKey);

        // The value associated with the returned key must be one of the inserted values.
        String anyValue = map.get(anyKey);
        assertThat(anyValue, Matchers.isOneOf("value1", "value2"));
    }
}
