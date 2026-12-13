package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Prepare a KeyMap with a few entries
        KeyMap<Integer> map = new KeyMap<>();
        map.put("abc", 1);
        map.put("def", 2);
        map.put("ghi", 3);

        // Use the (String, int, int) overload – it should behave exactly like get("abc")
        KeyMap<Integer> subMap = map.get("XYZabc", 3, 3); // substring = "abc"

        // Verify that the returned sub‑map is not null
        assertNotNull("The sub‑map returned by get(String,int,int) must not be null", subMap);

        // The sub‑map should contain the entry for the key "abc"
        assertEquals("The value for key \"abc\" must be preserved in the sub‑map",
                Integer.valueOf(1), subMap.get("abc"));

        // Keys that are not part of the substring should not be present
        assertNull("Key \"def\" must not be present in the sub‑map", subMap.get("def"));
        assertNull("Key \"ghi\" must not be present in the sub‑map", subMap.get("ghi"));

        // Verify that calling get with the same substring directly yields an equal sub‑map
        KeyMap<Integer> directSubMap = map.get("abc");
        assertEquals("Sub‑maps obtained via the two overloads must be equal", directSubMap, subMap);
    }
}
