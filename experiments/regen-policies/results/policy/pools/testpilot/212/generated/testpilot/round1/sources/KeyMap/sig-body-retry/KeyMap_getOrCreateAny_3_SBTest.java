package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getOrCreateAny_3_SBTest {

    @Test
    public void testGetOrCreateAny() {
        // Create a fresh KeyMap instance
        KeyMap<String> root = new KeyMap<>();

        // Initially, the 'any' map should be null, so getOrCreateAny() must create it
        KeyMap<String> anyFirst = root.getOrCreateAny();
        assertNotNull("First call should create a non‑null any map", anyFirst);

        // Subsequent calls must return the same instance (no new map created)
        KeyMap<String> anySecond = root.getOrCreateAny();
        assertSame("Subsequent call should return the same any map instance", anyFirst, anySecond);

        // Verify that the returned map behaves like a normal KeyMap.
        // In the current KeyMap implementation the values stored are themselves KeyMap instances,
        // so we store a child KeyMap and check that it can be retrieved via the second reference.
        KeyMap<String> child = new KeyMap<>();
        anyFirst.put("testKey", child);
        assertSame("Child map should be retrievable from the any map", child, anySecond.get("testKey"));
    }
}
