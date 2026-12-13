package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.function.Function;

/**
 * Tests for {@link KeyMap#map(java.util.function.Function)}.
 *
 * The original {@code KeyMap} implementation in this repository is not generic
 * (its value type is {@code Object}).  Therefore the test must use raw types
 * (or {@code KeyMap<Object>}) and cast where necessary.  This version of the
 * test works with the actual API while still exercising the {@code map}
 * functionality.
 */
public class KeyMap_map_30_STest {

    @Test
    public void testMap() {
        // -----------------------------------------------------------------
        // Arrange: create a KeyMap with a few entries (raw type is required)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        KeyMap original = new KeyMap();               // raw KeyMap
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // ---------------------------------------------------------------
        // Act: map the values to their lengths.
        // The mapping function works on Object values and returns Integer.
        // ---------------------------------------------------------------
        Function<Object, Integer> lengthFn = v -> ((String) v).length();
        @SuppressWarnings("unchecked")
        KeyMap mapped = original.map(lengthFn);       // raw KeyMap

        // ---------------------------------------------------------------
        // Assert: the returned map has the same keys
        // ---------------------------------------------------------------
        assertEquals("Mapped map should contain the same number of entries",
                original.size(), mapped.size());
        assertTrue("Mapped map should contain key 'first'",   mapped.containsKey("first"));
        assertTrue("Mapped map should contain key 'second'",  mapped.containsKey("second"));
        assertTrue("Mapped map should contain key 'third'",   mapped.containsKey("third"));

        // ---------------------------------------------------------------
        // Assert: each value is correctly transformed
        // ---------------------------------------------------------------
        assertEquals(Integer.valueOf(5), mapped.get("first"));   // "alpha".length() == 5
        assertEquals(Integer.valueOf(4), mapped.get("second"));  // "beta".length() == 4
        assertEquals(Integer.valueOf(5), mapped.get("third"));   // "gamma".length() == 5

        // ---------------------------------------------------------------
        // Assert: original map is unchanged
        // ---------------------------------------------------------------
        assertEquals("alpha", original.get("first"));
        assertEquals("beta",  original.get("second"));
        assertEquals("gamma", original.get("third"));

        // ---------------------------------------------------------------
        // Assert: a new instance is returned (not the same reference)
        // ---------------------------------------------------------------
        assertNotSame("map should return a new KeyMap instance", original, mapped);
    }
}
