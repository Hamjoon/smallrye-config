package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

public class KeyMap_map_30_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with known entries
        KeyMap<String> original = new KeyMap<>();
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // Act: map the values to their lengths
        Function<String, Integer> lengthFn = String::length;
        KeyMap<Integer> mapped = original.map(lengthFn);

        // Assert: the returned map is a new instance
        assertNotSame("map should return a new KeyMap instance", original, mapped);

        // Assert: size is preserved
        assertEquals("mapped map should have same size as original", original.size(), mapped.size());

        // Assert: each key maps to the correct transformed value
        assertEquals(Integer.valueOf(5), mapped.get("first"));
        assertEquals(Integer.valueOf(4), mapped.get("second"));
        assertEquals(Integer.valueOf(5), mapped.get("third"));

        // Assert: original map remains unchanged
        assertEquals("alpha", original.get("first"));
        assertEquals("beta", original.get("second"));
        assertEquals("gamma", original.get("third"));
    }
}
