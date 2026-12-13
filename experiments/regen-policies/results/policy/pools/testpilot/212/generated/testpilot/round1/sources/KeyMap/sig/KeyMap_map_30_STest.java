package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

/**
 * Tests for {@link KeyMap#map(java.util.function.Function)}.
 */
public class KeyMap_map_30_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with a few entries
        KeyMap<String> original = new KeyMap<>();
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // Act: map the values to their lengths
        Function<String, Integer> lengthFn = String::length;
        KeyMap<Integer> mapped = original.map(lengthFn);

        // Assert: the returned map has the same keys
        assertEquals("Mapped map should contain the same number of entries",
                original.size(), mapped.size());
        assertTrue("Mapped map should contain key 'first'", mapped.containsKey("first"));
        assertTrue("Mapped map should contain key 'second'", mapped.containsKey("second"));
        assertTrue("Mapped map should contain key 'third'", mapped.containsKey("third"));

        // Assert: each value is correctly transformed
        assertEquals(Integer.valueOf(5), mapped.get("first"));   // "alpha".length() == 5
        assertEquals(Integer.valueOf(4), mapped.get("second")); // "beta".length() == 4
        assertEquals(Integer.valueOf(5), mapped.get("third"));  // "gamma".length() == 5

        // Assert: original map is unchanged
        assertEquals("alpha", original.get("first"));
        assertEquals("beta", original.get("second"));
        assertEquals("gamma", original.get("third"));

        // Assert: a new instance is returned (not the same reference)
        assertNotSame("map should return a new KeyMap instance", original, mapped);
    }
}
