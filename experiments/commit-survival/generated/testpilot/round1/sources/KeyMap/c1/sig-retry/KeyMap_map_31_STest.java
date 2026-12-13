package io.smallrye.config;

import java.util.IdentityHashMap;
import java.util.function.BiFunction;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_map_31_STest {

    @Test
    public void testMap() {
        // Create a simple KeyMap<String> with a few entries
        KeyMap<String> original = new KeyMap<>();
        KeyMap<String> keyFirst = KeyMap.of("first");
        KeyMap<String> keySecond = KeyMap.of("second");
        original.put(keyFirst, "abc");
        original.put(keySecond, "de");

        // Cache that will be used by the map operation
        IdentityHashMap<KeyMap<String>, KeyMap<Integer>> cache = new IdentityHashMap<>();

        // Conversion function: turn a String into its length
        BiFunction<Object, String, Integer> lengthFn = (p, v) -> v.length();

        // First mapping – should produce a new KeyMap<Integer> with converted values
        KeyMap<Integer> mapped = original.map(null, lengthFn, cache);

        // Verify that the new map contains the same keys
        assertEquals(original.keySet(), mapped.keySet());

        // Verify that each value has been converted correctly
        assertEquals(Integer.valueOf(3), mapped.get(keyFirst));
        assertEquals(Integer.valueOf(2), mapped.get(keySecond));

        // The cache must now contain the mapping from the original to the new map
        assertTrue(cache.containsKey(original));
        assertSame(mapped, cache.get(original));

        // A second call with the same cache should return the cached instance
        KeyMap<Integer> mappedAgain = original.map(null, lengthFn, cache);
        assertSame("The second call should return the cached map instance", mapped, mappedAgain);
    }
}
