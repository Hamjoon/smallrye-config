package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_SBTest {

    @Test
    public void testGetOrCreateAny() {
        // Create a fresh KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First call should create a new 'any' map
        KeyMap<String> anyFirst = root.getOrCreateAny();
        assertNotNull("The first call to getOrCreateAny() should not return null", anyFirst);

        // Second call should return the same instance (no new map created)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same 'any' map instance", anyFirst, anySecond);

        // Verify that modifications on the returned map are visible through subsequent calls
        anyFirst.put("testKey", "testValue");
        assertEquals("Value put into the 'any' map should be retrievable via the same map",
                "testValue", anySecond.get("testKey"));
    }
}
