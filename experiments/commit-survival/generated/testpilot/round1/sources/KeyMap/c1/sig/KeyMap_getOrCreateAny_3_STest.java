package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_STest {

    @Test
    public void testGetOrCreateAny() {
        // Create a KeyMap whose values are themselves KeyMaps (the typical use‑case for the wildcard entry)
        KeyMap<KeyMap<String>> root = new KeyMap<>();

        // The first call must create the wildcard entry and return a non‑null map
        KeyMap<String> anyMapFirst = root.getOrCreateAny();
        assertNotNull("The any‑map should be created on first call", anyMapFirst);

        // Adding a value to the returned map must be reflected in the root under the wildcard key
        anyMapFirst.put("testKey", "testValue");
        // The wildcard key is defined by KeyMap.ANY (normally the string "*")
        KeyMap<String> anyMapFromRoot = root.get(KeyMap.ANY);
        assertNotNull("Root should contain the wildcard entry after a put", anyMapFromRoot);
        assertEquals("Value stored via the any‑map must be reachable through the root map",
                "testValue", anyMapFromRoot.get("testKey"));

        // A second call must return the same instance (no new map should be created)
        KeyMap<String> anyMapSecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same any‑map instance", anyMapFirst, anyMapSecond);
    }
}
