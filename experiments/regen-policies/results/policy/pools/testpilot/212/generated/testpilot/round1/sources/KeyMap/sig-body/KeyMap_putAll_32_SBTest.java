package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAll_32_SBTest {

    @Test
    public void testPutAll() {
        // Create the target map with a nested entry "a" -> subTarget
        KeyMap<String> target = new KeyMap<>();
        KeyMap<String> subTarget = new KeyMap<>();
        subTarget.put("x", new KeyMap<>()); // nested leaf under "a"
        target.put("a", subTarget);

        // Create the source map:
        // - entry "a" -> subSource (which has a different nested leaf)
        // - entry "b" -> an empty sub‑map
        KeyMap<String> source = new KeyMap<>();
        KeyMap<String> subSource = new KeyMap<>();
        subSource.put("y", new KeyMap<>()); // another nested leaf under "a"
        source.put("a", subSource);
        source.put("b", new KeyMap<>());

        // Perform the merge
        target.putAll(source);

        // Verify that the top‑level keys are merged correctly
        assertTrue("Target should contain key 'a'", target.containsKey("a"));
        assertTrue("Target should contain key 'b' after putAll", target.containsKey("b"));
        assertEquals("Target should have exactly 2 top‑level entries", 2, target.size());

        // Verify that the nested map under 'a' now contains both leaf entries 'x' and 'y'
        KeyMap<String> mergedSub = target.get("a");
        assertNotNull("Merged sub‑map for key 'a' should not be null", mergedSub);
        assertTrue("Merged sub‑map should contain leaf 'x'", mergedSub.containsKey("x"));
        assertTrue("Merged sub‑map should contain leaf 'y'", mergedSub.containsKey("y"));
        assertEquals("Merged sub‑map should have exactly 2 entries", 2, mergedSub.size());

        // Verify that the sub‑map for 'b' is present and empty (no further entries)
        KeyMap<String> subB = target.get("b");
        assertNotNull("Sub‑map for key 'b' should not be null", subB);
        assertTrue("Sub‑map for key 'b' should be empty", subB.isEmpty());
    }
}
