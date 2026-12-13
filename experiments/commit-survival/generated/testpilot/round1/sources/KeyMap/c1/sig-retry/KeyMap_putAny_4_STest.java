package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putAny_4_STest {

    /**
     * The {@code KeyMap} type is recursive – it maps a {@code String} key to another
     * {@code KeyMap<String>}.  Therefore the {@code put} method expects a
     * {@code KeyMap<String>} as the value, not a plain {@code String}.  The original
     * test tried to store raw strings which caused a compilation error.
     *
     * <p>This fixed test creates small leaf {@code KeyMap<String>} instances and
     * stores those as values.  It then verifies that {@code putAny} merges the
     * source map into the target map correctly: existing keys are overridden,
     * new keys are added, the original map instance is returned, and the source
     * map remains unchanged.</p>
     */
    @Test
    public void testPutAny() {
        // ----- build leaf maps (the values stored in the top‑level map) -----
        KeyMap<String> leafA = new KeyMap<>(); // value for key "a"
        leafA.put("inner", new KeyMap<>());    // any non‑null value is fine

        KeyMap<String> leafBTarget = new KeyMap<>(); // original value for key "b"
        leafBTarget.put("inner", new KeyMap<>());

        KeyMap<String> leafBSource = new KeyMap<>(); // overriding value for key "b"
        leafBSource.put("inner", new KeyMap<>());

        KeyMap<String> leafC = new KeyMap<>(); // value for new key "c"
        leafC.put("inner", new KeyMap<>());

        // ----- create the target map and populate it with two entries -----
        KeyMap<String> target = new KeyMap<>();
        target.put("a", leafA);
        target.put("b", leafBTarget);

        // ----- create the source map that will be merged into the target -----
        KeyMap<String> source = new KeyMap<>();
        source.put("b", leafBSource); // same key as in target – should be overridden
        source.put("c", leafC);       // new key – should be added

        // ----- perform the merge -----
        KeyMap<String> returned = target.putAny(source);

        // The method should return the same instance it was called on
        assertSame("putAny should return the original map instance", target, returned);

        // Existing entries that are not overridden must stay unchanged
        assertSame("leafA must stay unchanged for key 'a'", leafA, target.get("a"));

        // The entry with the same key must be overridden by the source map's value
        assertSame("leafBSource must replace leafBTarget for key 'b'",
                leafBSource, target.get("b"));

        // New entries from the source map must be present
        assertSame("leafC must be present for new key 'c'", leafC, target.get("c"));

        // The resulting map must contain exactly three entries
        assertEquals("Map should contain three entries after merge", 3, target.size());

        // Ensure the source map is left untouched
        assertSame("source must still contain leafBSource for key 'b'", leafBSource, source.get("b"));
        assertSame("source must still contain leafC for key 'c'", leafC, source.get("c"));
        assertEquals("Source map size must remain unchanged", 2, source.size());
    }
}
