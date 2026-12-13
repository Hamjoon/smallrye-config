package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class KeyMap_getAny_2_SBTest {

    @Test
    public void testGetAny() {
        // Create a KeyMap instance with String values
        KeyMap<String> map = new KeyMap<>();

        // Populate the map with a wildcard entry so that the "any" map is created.
        // In SmallRye Config the wildcard key is "*".
        map.put("*", "anyValue");

        // The any map should now be non‑null
        KeyMap<String> anyFirst = map.getAny();
        assertNotNull("getAny() should return a non‑null KeyMap after a wildcard entry is added", anyFirst);

        // Subsequent calls should return the same instance
        KeyMap<String> anySecond = map.getAny();
        assertSame("Multiple calls to getAny() should return the same instance", anyFirst, anySecond);
    }
}
