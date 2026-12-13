package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.IdentityHashMap;
import java.util.function.BiFunction;

/**
 * Tests for {@link KeyMap#map(Object, java.util.function.BiFunction, java.util.IdentityHashMap)}.
 */
public class KeyMap_map_31_STest {

    @Test
    public void testMap() {
        // Prepare a source KeyMap with simple String values
        KeyMap<String> source = new KeyMap<>();
        source.put("first", "1");
        source.put("second", "2");
        source.put("third", "3");

        // The parameter that will be supplied to the conversion function
        Integer offset = 10;

        // Conversion: turn the String value into an Integer and add the offset
        BiFunction<Integer, String, Integer> conversion = (p, v) -> Integer.parseInt(v) + p;

        // Cache that the map method may populate
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();

        // Execute the map operation
        KeyMap<Integer> result = source.map(offset, conversion, cache);

        // Verify that a new KeyMap instance is returned
        assertNotSame("Resulting map should be a new instance", source, result);

        // Verify size is preserved
        assertEquals("Resulting map should have the same size as the source", source.size(), result.size());

        // Verify each entry has been correctly transformed
        assertEquals(Integer.valueOf(11), result.get("first"));
        assertEquals(Integer.valueOf(12), result.get("second"));
        assertEquals(Integer.valueOf(13), result.get("third"));

        // Verify the cache now contains the mapping from the original to the transformed map
        assertTrue("Cache should contain the source map as a key", cache.containsKey(source));
        assertSame("Cache should map the source to the exact result instance", result, cache.get(source));
    }
}
