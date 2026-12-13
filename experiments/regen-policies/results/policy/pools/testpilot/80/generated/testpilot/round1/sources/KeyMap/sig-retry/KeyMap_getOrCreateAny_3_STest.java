package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_STest {

    @Test
    public void testGetOrCreateAny() {
        // Create an empty KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // First call should create a non‑null wildcard map
        KeyMap<String> anyFirst = root.getOrCreateAny();
        assertNotNull("The first call to getOrCreateAny() must not return null", anyFirst);

        // Subsequent calls must return the same instance (cached)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent calls to getOrCreateAny() must return the same instance",
                anyFirst, anySecond);

        // The returned map should behave like a normal map – putting a value should be visible
        anyFirst.putValue("sampleKey", "sampleValue");
        assertEquals("The value put into the any‑map must be retrievable via the same map",
                "sampleValue", anySecond.getValue("sampleKey"));

        // Ensure that the value is also visible when accessed through the root map via the wildcard
        // (KeyMap treats the wildcard map as a child; getOrCreateAny() returns that child)
        assertEquals("The value must be reachable through the root's any‑map",
                "sampleValue", root.getOrCreateAny().getValue("sampleKey"));
    }
}
