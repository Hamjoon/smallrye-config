package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link KeyMap#putAll(Map)}.
 */
public class KeyMap_putAll_33_STest {

    @Test
    public void testPutAll() {
        // ----- arrange -------------------------------------------------------
        // a target KeyMap that already contains a simple entry
        KeyMap<String> target = new KeyMap<>();
        target.put("root", "rootValue");

        // a nested KeyMap that will be supplied via the map argument of putAll
        KeyMap<String> nested = new KeyMap<>();
        nested.put("inner", "innerValue");
        nested.put("inner2", "innerValue2");

        // the map argument: key -> nested KeyMap
        Map<String, KeyMap<String>> source = new HashMap<>();
        source.put("nested", nested);

        // ----- act -----------------------------------------------------------
        target.putAll(source);

        // ----- assert --------------------------------------------------------
        // original entry must still be present
        assertEquals("rootValue", target.get("root"));

        // entries from the nested map must be flattened with the prefix key
        assertEquals("innerValue", target.get("nested.inner"));
        assertEquals("innerValue2", target.get("nested.inner2"));

        // total size must be 3 (1 original + 2 flattened entries)
        assertEquals(3, target.size());

        // ----- additional scenario: overwriting an existing nested key -----
        KeyMap<String> overwrite = new KeyMap<>();
        overwrite.put("inner", "newInnerValue");
        source.put("nested", overwrite); // replace the previous nested map

        target.putAll(source); // putAll again with the same top‑level key

        // the value for the nested key must be replaced
        assertEquals("newInnerValue", target.get("nested.inner"));
        // the other nested entry that is not present in the new map must stay unchanged
        assertEquals("innerValue2", target.get("nested.inner2"));
        // size must still be 3 (no new keys added, just one value overwritten)
        assertEquals(3, target.size());
    }
}
