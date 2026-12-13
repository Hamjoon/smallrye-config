package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBTest {

    @Test
    public void testGet() {
        // Create a KeyMap and populate it with hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "value1");
        map.put("foo.baz", "value2");
        map.put("qux.quux", "value3");

        // Direct prefix lookup using the full key
        KeyMap<String> direct = map.get("foo");

        // Prefix lookup using the (String, int, int) overload.
        // The substring of "foo.bar" from offset 0 with length 3 is "foo".
        KeyMap<String> viaOffsets = map.get("foo.bar", 0, 3);

        // The two sub‑maps must be equal
        assertEquals("Sub‑maps obtained via direct key and via offsets should be equal", direct, viaOffsets);

        // Verify that the sub‑map contains the expected entries
        assertEquals("value1", viaOffsets.get("bar"));
        assertEquals("value2", viaOffsets.get("baz"));
        // The sub‑map must not contain unrelated keys
        assertNull("Unrelated key should not be present in the sub‑map", viaOffsets.get("qux"));
    }
}
