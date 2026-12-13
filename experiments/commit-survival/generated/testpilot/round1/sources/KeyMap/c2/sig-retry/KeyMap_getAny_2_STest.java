package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link KeyMap#getAny()}.
 *
 * <p>The {@code KeyMap} implementation stores values keyed by other {@code KeyMap}
 * instances (i.e. the key type is {@code KeyMap<V>}). Therefore the test must
 * use {@code KeyMap} objects as keys when inserting entries and must treat the
 * result of {@code getAny()} as a key, not as a value.</p>
 */
public class KeyMap_getAny_2_STest {

    @Test
    public void testGetAny() {
        // Create an empty KeyMap and verify that getAny() returns null
        KeyMap<String> emptyMap = new KeyMap<>();
        assertNull("getAny() should return null for an empty map", emptyMap.getAny());

        // Populate the map with two entries using KeyMap instances as keys
        KeyMap<String> keyFirst = new KeyMap<>();
        KeyMap<String> keySecond = new KeyMap<>();

        emptyMap.put(keyFirst, "one");
        emptyMap.put(keySecond, "two");

        // getAny() should now return a non‑null key that is one of the inserted keys
        KeyMap<String> anyKey = emptyMap.getAny();
        assertNotNull("getAny() should return a key when the map is non‑empty", anyKey);

        // Retrieve the value associated with the returned key and verify it is one of the expected values
        String anyValue = emptyMap.get(anyKey);
        assertNotNull("The value for the returned key should not be null", anyValue);
        assertThat(anyValue, Matchers.anyOf(Matchers.is("one"), Matchers.is("two")));
    }
}
