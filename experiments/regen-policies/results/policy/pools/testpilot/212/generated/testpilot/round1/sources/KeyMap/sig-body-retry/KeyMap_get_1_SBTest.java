package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Prepare a KeyMap whose values are themselves (empty) KeyMaps.
        // This matches the signature of the stubbed KeyMap where put expects a KeyMap<V>.
        KeyMap<Integer> map = new KeyMap<>();
        map.put("abc", new KeyMap<>()); // value is a (empty) sub‑map
        map.put("def", new KeyMap<>());
        map.put("ghi", new KeyMap<>());

        // Use the (String, int, int) overload – it should behave exactly like get("abc")
        // The substring "abc" starts at index 3 and ends at index 6 (exclusive) in "XYZabc".
        KeyMap<Integer> subMap = map.get("XYZabc", 3, 6); // substring = "abc"

        // Verify that the returned sub‑map is not null
        assertNotNull("The sub‑map returned by get(String,int,int) must not be null", subMap);

        // The sub‑map should contain the entry for the key "abc"
        assertNotNull("The entry for key \"abc\" must be present in the sub‑map", subMap.get("abc"));

        // Keys that are not part of the substring should not be present
        assertNull("Key \"def\" must not be present in the sub‑map", subMap.get("def"));
        assertNull("Key \"ghi\" must not be present in the sub‑map", subMap.get("ghi"));

        // Verify that calling get with the same substring directly yields an equal sub‑map
        KeyMap<Integer> directSubMap = map.get("abc");
        assertEquals("Sub‑maps obtained via the two overloads must be equal", directSubMap, subMap.get("abc"));
    }
}
