package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link KeyMap#putAll(KeyMap)}.
 */
public class KeyMap_putAll_32_SBTest {

    @Test
    public void testPutAll() {
        // ----- set‑up target map -------------------------------------------------
        // target:  { "parent" -> { "child1" -> empty sub‑map } }
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> parentTarget = new KeyMap<>();
        parentTarget.put("child1", new KeyMap<>()); // leaf entry
        target.put("parent", parentTarget);

        // ----- set‑up source map -------------------------------------------------
        // source: { "parent" -> { "child2" -> empty sub‑map } }
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> parentSource = new KeyMap<>();
        parentSource.put("child2", new KeyMap<>()); // another leaf entry
        source.put("parent", parentSource);

        // ----- exercise the method under test ------------------------------------
        target.putAll(source);

        // ----- verify that the top‑level key is still present --------------------
        assertTrue("Target must contain the key 'parent' after putAll", target.containsKey("parent"));

        // ----- retrieve the merged sub‑map ---------------------------------------
        Map<String, KeyMap<String>> mergedSubMap = target.get("parent");
        assertNotNull("Merged sub‑map for key 'parent' must not be null", mergedSubMap);

        // ----- verify that both child entries are present ------------------------
        assertTrue("Merged sub‑map must contain 'child1'", mergedSubMap.containsKey("child1"));
        assertTrue("Merged sub‑map must contain 'child2'", mergedSubMap.containsKey("child2"));

        // ----- verify that the leaf values are still empty sub‑maps ---------------
        assertTrue("Value for 'child1' must be an empty KeyMap",
                mergedSubMap.get("child1").isEmpty());
        assertTrue("Value for 'child2' must be an empty KeyMap",
                mergedSubMap.get("child2").isEmpty());

        // ----- ensure that no extra keys were introduced -------------------------
        assertEquals("Merged sub‑map must contain exactly two entries", 2, mergedSubMap.size());
    }
}
