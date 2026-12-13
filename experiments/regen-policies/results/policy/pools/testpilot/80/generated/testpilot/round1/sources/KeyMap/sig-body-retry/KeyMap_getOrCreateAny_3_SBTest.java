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
        assertNotNull("The first call to getOrCreateAny() must not return null", anyFirst);
        assertTrue("The returned object must be a KeyMap", anyFirst instanceof KeyMap);

        // Subsequent calls must return the same instance (no new map created)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent calls must return the same KeyMap instance", anyFirst, anySecond);

        // The returned map should behave like a normal map – put and get must work.
        // Since KeyMap<String> stores other KeyMap<String> instances as values,
        // we store a nested KeyMap as the value.
        KeyMap<String> nested = new KeyMap<>();
        anyFirst.put("sampleKey", nested);
        assertSame("The nested map stored must be retrievable",
                nested, anySecond.get("sampleKey"));
    }
}
