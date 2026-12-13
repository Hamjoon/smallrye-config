package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Function;

/**
 * Tests for {@link KeyMap#map(Function)}.
 */
public class KeyMap_map_30_SBTest {

    @Test
    public void testMap() {
        // create a KeyMap with String values
        KeyMap<String> original = new KeyMap<>();
        original.put("one", "1");
        original.put("two", "2");
        original.put("three", "3");

        // conversion function: String -> Integer
        Function<String, Integer> toInt = Integer::valueOf;

        // invoke map
        KeyMap<Integer> mapped = original.map(toInt);

        // verify the size is preserved
        assertEquals("Mapped map should have the same number of entries", original.size(), mapped.size());

        // verify each entry is converted correctly
        assertEquals(Integer.valueOf(1), mapped.get("one"));
        assertEquals(Integer.valueOf(2), mapped.get("two"));
        assertEquals(Integer.valueOf(3), mapped.get("three"));

        // ensure the original map is unchanged
        assertEquals("1", original.get("one"));
        assertEquals("2", original.get("two"));
        assertEquals("3", original.get("three"));
    }
}
