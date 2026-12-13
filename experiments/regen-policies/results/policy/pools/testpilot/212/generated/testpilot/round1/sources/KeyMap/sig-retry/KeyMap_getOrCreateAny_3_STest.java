package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_STest {

    @Test
    public void testGetOrCreateAny() {
        // Create an empty KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First call should create the internal "any" map and return it
        KeyMap<String> anyMapFirst = root.getOrCreateAny();
        assertNotNull("The first any‑map must not be null", anyMapFirst);
        assertTrue("The any‑map should be empty initially", anyMapFirst.isEmpty());

        // Subsequent calls must return the same instance (no new map created)
        KeyMap<String> anyMapSecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same any‑map instance", anyMapFirst, anyMapSecond);

        // Put a nested KeyMap into the any‑map and verify it is reflected in the root map
        KeyMap<String> nested = new KeyMap<>();
        anyMapFirst.put("someKey", nested);
        assertSame("The stored value must be the same nested map", nested, anyMapFirst.get("someKey"));
        assertSame("The root map must expose the same entry through getOrCreateAny()", nested,
                root.getOrCreateAny().get("someKey"));

        // The root map size should reflect the entry added to the any‑map
        assertEquals("Root map size must account for entries added via any‑map", 1, root.size());
    }
}
