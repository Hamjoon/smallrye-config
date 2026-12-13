package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_STest {

    @Test
    public void testGetOrCreateAny() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // The any‑map should be created lazily and never be null
        KeyMap<String> anyMapFirst = map.getOrCreateAny();
        assertNotNull("First call to getOrCreateAny() must not return null", anyMapFirst);

        // Subsequent calls must return the same instance (cached)
        KeyMap<String> anyMapSecond = map.getOrCreateAny();
        assertSame("Subsequent calls to getOrCreateAny() must return the same instance",
                anyMapFirst, anyMapSecond);

        // The any‑map behaves like a normal map – we can put and get values
        anyMapFirst.put("defaultKey", "defaultValue");
        assertEquals("Value stored in the any‑map must be retrievable",
                "defaultValue", anyMapFirst.get("defaultKey"));
        assertEquals("Retrieving via a second reference must yield the same value",
                "defaultValue", anyMapSecond.get("defaultKey"));

        // Adding a regular entry to the main map must not affect the any‑map
        map.put("specificKey", "specificValue");
        assertNull("The any‑map must not contain entries from the main map",
                anyMapFirst.get("specificKey"));
        assertEquals("The main map must still contain its own entry",
                "specificValue", map.get("specificKey"));
    }
}
