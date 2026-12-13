package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Build a KeyMap with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "bar");
        map.put("foo.baz", "baz");
        map.put("foo.qux", "qux");
        map.put("other", "oth");

        // Direct call using the full key
        KeyMap<String> direct = map.get("foo");
        assertNotNull("Direct sub‑map must not be null", direct);
        assertEquals(3, direct.size());
        assertTrue(direct.containsKey("foo.bar"));
        assertTrue(direct.containsKey("foo.baz"));
        assertTrue(direct.containsKey("foo.qux"));
        assertFalse(direct.containsKey("other"));
        assertEquals("bar", direct.get("foo.bar"));
        assertEquals("baz", direct.get("foo.baz"));
        assertEquals("qux", direct.get("foo.qux"));

        // Call using the overload with offset/length – same substring "foo"
        KeyMap<String> viaOffset = map.get("xxfooYY", 2, 3);
        assertNotNull("Sub‑map obtained via offset must not be null", viaOffset);
        assertEquals(direct, viaOffset);

        // Another variant: offset 0, length 3 on a key that is exactly "foo"
        KeyMap<String> viaZeroOffset = map.get("foo", 0, 3);
        assertEquals(direct, viaZeroOffset);

        // Verify that a non‑existent prefix yields an empty (but non‑null) map
        KeyMap<String> empty = map.get("nonexistent", 0, 11);
        assertNotNull(empty);
        assertTrue(empty.isEmpty());
    }
}
