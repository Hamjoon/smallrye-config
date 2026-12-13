package io.smallrye.config;

import io.smallrye.config.KeyMap;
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
        map.put("first", "value1");
        map.put("second", "value2");

        // getAny() must return a non‑null value that belongs to the map.
        String any = map.getAny();
        assertNotNull("getAny() should not return null when the map contains entries", any);
        // The exact value depends on the internal ordering; accept either of the inserted values.
        assertThat(any, Matchers.isOneOf("value1", "value2"));
    }
}
