package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.BiFunction;

public class KeyMap_map_29_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with a few entries
        KeyMap<Integer> original = new KeyMap<>();
        original.put("one", 1);
        original.put("two", 2);
        original.put("three", 3);

        // Parameter that will be passed to the conversion function
        String prefix = "val-";

        // Conversion function: prepend the prefix to the original value
        BiFunction<String, Integer, String> conversion = (p, v) -> p + v;

        // Act: map the original KeyMap to a new KeyMap using the conversion function
        KeyMap<String> mapped = original.map(prefix, conversion);

        // Assert: the resulting map has the same keys but transformed values
        assertEquals("Resulting map should contain the same number of entries",
                original.size(), mapped.size());

        assertEquals("val-1", mapped.get("one"));
        assertEquals("val-2", mapped.get("two"));
        assertEquals("val-3", mapped.get("three"));

        // The original map must remain unchanged
        assertEquals(Integer.valueOf(1), original.get("one"));
        assertEquals(Integer.valueOf(2), original.get("two"));
        assertEquals(Integer.valueOf(3), original.get("three"));

        // The returned map must be a different instance
        assertNotSame("map() should return a new KeyMap instance", original, mapped);
    }
}
