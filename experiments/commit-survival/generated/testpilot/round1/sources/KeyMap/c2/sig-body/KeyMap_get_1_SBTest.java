package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a KeyMap and populate it with a few entries
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "value1");
        map.put("foobar", "value2");
        map.put("bar", "value3");

        // Use the overload that takes (String, int, int)
        KeyMap<String> subMapViaOffsets = map.get("foobar", 0, 3); // should be equivalent to map.get("foo")
        // Use the direct overload for comparison
        KeyMap<String> subMapDirect = map.get("foo");

        // The two results must be equal – the method should simply delegate to substring()
        assertEquals("The sub‑map obtained via offsets should equal the one obtained via direct key", subMapDirect, subMapViaOffsets);

        // Additionally, verify that the sub‑map contains the expected entry
        assertTrue("Sub‑map should contain the key \"foo\"", subMapViaOffsets.containsKey("foo"));
        assertEquals("value1", subMapViaOffsets.get("foo"));
    }
}
