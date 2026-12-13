package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_SBTest {

    @Test
    public void testPutAll() {
        // Create the first map with two top‑level entries: "a" and "c"
        KeyMap<String> map1 = new KeyMap<>();
        KeyMap<String> subA1 = new KeyMap<>();
        KeyMap<String> subC1 = new KeyMap<>();
        // putIfAbsent returns the previous value (null here) – we only need the side‑effect
        map1.putIfAbsent("a", subA1);
        map1.putIfAbsent("c", subC1);

        // Create the second map with overlapping key "a" and a new key "e"
        KeyMap<String> map2 = new KeyMap<>();
        KeyMap<String> subA2 = new KeyMap<>();
        KeyMap<String> subE2 = new KeyMap<>();
        map2.putIfAbsent("a", subA2);
        map2.putIfAbsent("e", subE2);

        // Add a nested entry under the overlapping key "a" in map2
        KeyMap<String> nestedD = new KeyMap<>();
        subA2.putIfAbsent("d", nestedD);

        // Perform the merge
        map1.putAll(map2);

        // ---- Verify top‑level keys ----
        // map1 should now contain the original keys "a" and "c" plus the new key "e"
        assertTrue("map1 should contain key 'a'", map1.containsKey("a"));
        assertTrue("map1 should contain key 'c'", map1.containsKey("c"));
        assertTrue("map1 should contain key 'e' after putAll", map1.containsKey("e"));

        // ---- Verify that the nested structure under the overlapping key was merged ----
        KeyMap<String> resultSubA = map1.get("a");
        assertNotNull("Sub‑map for key 'a' should not be null", resultSubA);
        // The nested key 'd' from map2 must be present
        assertTrue("Sub‑map for 'a' should contain nested key 'd'", resultSubA.containsKey("d"));
        // The original sub‑map (subA1) had no entries, but we still expect it to be the same instance
        // because putIfAbsent returned the existing map and putAll merged into it.
        assertSame("The sub‑map instance for 'a' should be the original one", subA1, resultSubA);

        // ---- Verify that the new top‑level entry 'e' has the correct sub‑map instance ----
        KeyMap<String> resultSubE = map1.get("e");
        assertNotNull("Sub‑map for key 'e' should not be null", resultSubE);
        assertSame("The sub‑map instance for 'e' should be the one supplied by map2", subE2, resultSubE);
    }
}
