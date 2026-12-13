package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a root KeyMap
        KeyMap<String> map = new KeyMap<>();

        // Build the hierarchical structure manually because the stubbed
        // KeyMap.put method expects a sub‑map as the value.
        KeyMap<String> fooMap = new KeyMap<>();
        fooMap.put("bar", "value1");
        fooMap.put("baz", "value2");
        map.put("foo", fooMap);

        KeyMap<String> quxMap = new KeyMap<>();
        quxMap.put("quux", "value3");
        map.put("qux", quxMap);

        // Direct prefix lookup using the full key
        KeyMap<String> direct = map.get("foo");

        // Prefix lookup using the (String, int, int) overload.
        // The substring of "foo.bar" from offset 0 with length 3 is "foo".
        KeyMap<String> viaOffsets = map.get("foo.bar", 0, 3);

        // The two sub‑maps must be equal
        assertEquals("Sub‑maps obtained via direct key and via offsets should be equal",
                direct, viaOffsets);

        // Verify that the sub‑map contains the expected entries
        assertEquals("value1", viaOffsets.get("bar"));
        assertEquals("value2", viaOffsets.get("baz"));

        // The sub‑map must not contain unrelated keys
        assertNull("Unrelated key should not be present in the sub‑map",
                viaOffsets.get("qux"));
    }
}
