package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_SBTest {

    @Test
    public void testGetOrCreateAny() {
        // Create a root KeyMap with no "any" child yet
        KeyMap<String> root = new KeyMap<>();

        // First call should create a new "any" map
        KeyMap<String> anyFirst = root.getOrCreateAny();
        assertNotNull("The first call should return a non‑null map", anyFirst);
        assertTrue("The newly created map should be empty", anyFirst.isEmpty());

        // Add an entry to the created map
        anyFirst.put("testKey", "testValue");

        // Second call should return the same instance (not a new one)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same instance", anyFirst, anySecond);

        // The previously added entry must be visible through the second reference
        assertEquals("The value should be preserved across calls", "testValue", anySecond.get("testKey"));
    }
}
