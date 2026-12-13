package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_12_SBTest {

    @Test
    public void testFind() {
        // Build a simple hierarchy:
        //   one.two.three -> "value1"
        //   one.four      -> "value2"
        KeyMap<String> map = new KeyMap<>();
        // Use the API that stores a leaf value – `putValue` – instead of the
        // inherited `Map.put` which expects a sub‑map.
        map.putValue("one.two.three", "value1");
        map.putValue("one.four", "value2");

        // 1. Existing intermediate path – should return a non‑null sub‑map
        KeyMap<String> subMap = map.find("one.two");
        assertNotNull("find(\"one.two\") must return a non‑null sub‑map", subMap);

        // 2. Existing leaf path – also returns a (leaf) sub‑map (not null)
        KeyMap<String> leafMap = map.find("one.four");
        assertNotNull("find(\"one.four\") must return a non‑null sub‑map for a leaf key", leafMap);

        // 3. Non‑existent path – must return null
        assertNull("find on a non‑existent path must return null", map.find("one.two.four"));
        assertNull("find on a completely unknown root must return null", map.find("unknown"));
    }
}
