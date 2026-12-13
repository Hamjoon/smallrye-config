package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getAny_2_SBTest {

    @Test
    public void testGetAny() {
        // Create a KeyMap instance with String values
        KeyMap<String> map = new KeyMap<>();

        // The any map should never be null
        KeyMap<String> anyFirst = map.getAny();
        assertNotNull("getAny() should return a non‑null KeyMap", anyFirst);

        // Subsequent calls should return the same instance
        KeyMap<String> anySecond = map.getAny();
        assertSame("Multiple calls to getAny() should return the same instance", anyFirst, anySecond);
    }
}
