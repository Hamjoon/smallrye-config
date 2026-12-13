package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a top‑level KeyMap. The values stored in this map are themselves
        // KeyMap<String> instances (this matches the actual SmallRye Config API).
        KeyMap<String> map = new KeyMap<>();

        // Build a sub‑map that will be associated with the key "foo".
        KeyMap<String> fooSubMap = new KeyMap<>();
        fooSubMap.put("value", "value1");   // leaf entry inside the sub‑map
        fooSubMap.put("other", "value2");   // an additional entry to make the map non‑trivial

        // Populate the top‑level map. Both "foo" and "foobar" point to the same sub‑map.
        map.put("foo", fooSubMap);
        map.put("foobar", fooSubMap);
        map.put("bar", new KeyMap<>()); // another entry that should be ignored by the test

        // Use the overload that takes (String, int, int)
        // This should be equivalent to map.get("foo")
        KeyMap<String> subMapViaOffsets = map.get("foobar", 0, 3);
        // Direct overload for comparison
        KeyMap<String> subMapDirect = map.get("foo");

        // The two results must be equal – the method should simply delegate to substring()
        assertEquals(
                "The sub‑map obtained via offsets should equal the one obtained via direct key",
                subMapDirect,
                subMapViaOffsets);

        // Verify that the sub‑map contains the expected entry
        assertTrue("Sub‑map should contain the key \"value\"", subMapViaOffsets.containsKey("value"));
        assertEquals("value1", subMapViaOffsets.get("value"));
    }
}
