package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Build a KeyMap with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "value1");
        map.put("foo.baz", "value2");
        map.put("other", "value3");

        // Use the (String, int, int) overload – the substring "foo" (offset 0, length 3)
        KeyMap<String> subViaOffset = map.get("foo.bar", 0, 3); // equivalent to map.get("foo")
        // Direct call for comparison
        KeyMap<String> subDirect = map.get("foo");

        // The two sub‑maps must behave identically
        assertEquals(subDirect.get("bar"), subViaOffset.get("bar"));
        assertEquals(subDirect.get("baz"), subViaOffset.get("baz"));
        assertNull(subViaOffset.get("nonexistent"));

        // Verify that the values are the expected ones
        assertEquals("value1", subViaOffset.get("bar"));
        assertEquals("value2", subViaOffset.get("baz"));
    }
}
