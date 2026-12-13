package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

public class KeyMap_map_30_STest {

    @Test
    public void testMap() {
        // Arrange: create a KeyMap with a few entries
        KeyMap<Object> original = new KeyMap<>();
        original.put("first", "alpha");
        original.put("second", "beta");
        original.put("third", "gamma");

        // Act: map the values to their lengths
        Function<Object, Integer> lengthFn = o -> ((String) o).length();
        KeyMap<Integer> mapped = original.map(lengthFn);

        // Assert: a new KeyMap instance is returned
        assertNotSame("map should return a new KeyMap instance", original, mapped);

        // Assert: the keys are preserved (order is deterministic for KeyMap)
        assertEquals("first", mapped.keySet().toArray()[0]);
        assertEquals("second", mapped.keySet().toArray()[1]);
        assertEquals("third", mapped.keySet().toArray()[2]);

        // Assert: each value is correctly transformed
        assertEquals(Integer.valueOf(5), mapped.get("first"));   // "alpha".length() == 5
        assertEquals(Integer.valueOf(4), mapped.get("second")); // "beta".length() == 4
        assertEquals(Integer.valueOf(5), mapped.get("third"));  // "gamma".length() == 5

        // Assert: the original map is unchanged
        assertEquals("alpha", original.get("first"));
        assertEquals("beta", original.get("second"));
        assertEquals("gamma", original.get("third"));
    }
}
