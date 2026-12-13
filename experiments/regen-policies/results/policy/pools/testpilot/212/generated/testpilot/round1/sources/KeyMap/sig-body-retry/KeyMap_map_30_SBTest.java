package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;
import java.util.Map;

/**
 * Tests for {@link KeyMap#map(java.util.function.Function)}.
 */
public class KeyMap_map_30_SBTest {

    @Test
    public void testMap() {
        // create a KeyMap with a few entries
        KeyMap<String> original = new KeyMap<>();
        original.putAll(Map.of(
                "one", "1",
                "two", "2",
                "three", "3"
        ));

        // conversion function: String -> Integer
        Function<String, Integer> toInt = Integer::valueOf;

        // invoke the method under test
        KeyMap<Integer> mapped = original.map(toInt);

        // the returned map must be a different instance
        assertNotSame("map() should return a new KeyMap instance", original, mapped);

        // original map must stay unchanged
        assertEquals("original map value for 'one' must stay as String", "1", original.get("one"));
        assertEquals("original map size must stay unchanged", 3, original.size());

        // mapped values must be correctly converted
        assertEquals("mapped value for 'one' must be Integer 1", Integer.valueOf(1), mapped.get("one"));
        assertEquals("mapped value for 'two' must be Integer 2", Integer.valueOf(2), mapped.get("two"));
        assertEquals("mapped value for 'three' must be Integer 3", Integer.valueOf(3), mapped.get("three"));

        // size must be preserved
        assertEquals("mapped map must have same size as original", original.size(), mapped.size());
    }
}
