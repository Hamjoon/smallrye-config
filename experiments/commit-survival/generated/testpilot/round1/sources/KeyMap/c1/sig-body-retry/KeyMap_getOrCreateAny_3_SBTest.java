package io.smallrye.config;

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

        // Second call should return the same instance (not a new one)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same instance", anyFirst, anySecond);
        assertTrue("The map should still be empty", anySecond.isEmpty());
    }
}
