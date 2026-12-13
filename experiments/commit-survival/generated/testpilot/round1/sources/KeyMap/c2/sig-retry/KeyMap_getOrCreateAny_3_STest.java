package io.smallrye.config;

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

        // The any‑map behaves like a normal hierarchical map – we can put and get values
        KeyMap<String> defaultEntry = new KeyMap<>();
        defaultEntry.setValue("defaultValue");
        anyMapFirst.put("defaultKey", defaultEntry);

        assertEquals("Value stored in the any‑map must be retrievable",
                "defaultValue", anyMapFirst.get("defaultKey").getValue());
        assertEquals("Retrieving via a second reference must yield the same value",
                "defaultValue", anyMapSecond.get("defaultKey").getValue());

        // Adding a regular entry to the main map must not affect the any‑map
        KeyMap<String> specificEntry = new KeyMap<>();
        specificEntry.setValue("specificValue");
        map.put("specificKey", specificEntry);

        assertNull("The any‑map must not contain entries from the main map",
                anyMapFirst.get("specificKey"));
        assertEquals("The main map must still contain its own entry",
                "specificValue", map.get("specificKey").getValue());
    }
}
