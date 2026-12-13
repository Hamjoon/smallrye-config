package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // Create an empty KeyMap and verify that getAny() returns null
        KeyMap<String> emptyMap = new KeyMap<>();
        assertNull("getAny() should return null for an empty map", emptyMap.getAny());

        // Populate the map with two entries
        emptyMap.put("first", "one");
        emptyMap.put("second", "two");

        // getAny() should now return a non‑null value that is one of the inserted values
        String anyValue = emptyMap.getAny();
        assertNotNull("getAny() should return a value when the map is non‑empty", anyValue);
        assertThat(anyValue, Matchers.anyOf(Matchers.is("one"), Matchers.is("two")));
    }
}
