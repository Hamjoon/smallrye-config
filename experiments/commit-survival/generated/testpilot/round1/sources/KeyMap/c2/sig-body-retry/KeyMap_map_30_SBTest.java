package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.function.Function;

/**
 * Tests for {@link KeyMap#map(java.util.function.Function)}.
 */
public class KeyMap_map_30_SBTest {

    @Test
    public void testMap() {
        // Create a KeyMap with String values using putAll (avoids the problematic put signature)
        KeyMap<String> original = new KeyMap<>();
        original.putAll(Map.of(
                "one", "1",
                "two", "2",
                "three", "3"
        ));

        // Conversion function: String -> Integer
        Function<String, Integer> toInteger = Integer::valueOf;

        // Apply the map conversion
        KeyMap<Integer> converted = original.map(toInteger);

        // Verify that the converted map contains the expected Integer values
        assertEquals(Integer.valueOf(1), converted.get("one"));
        assertEquals(Integer.valueOf(2), converted.get("two"));
        assertEquals(Integer.valueOf(3), converted.get("three"));

        // Verify that the size is preserved
        assertEquals(original.size(), converted.size());

        // Verify that the original map is unchanged
        assertEquals("1", original.get("one"));
        assertEquals("2", original.get("two"));
        assertEquals("3", original.get("three"));
    }
}
