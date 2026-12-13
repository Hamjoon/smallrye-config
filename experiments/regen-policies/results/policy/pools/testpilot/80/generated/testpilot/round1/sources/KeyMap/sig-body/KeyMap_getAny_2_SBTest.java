package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class KeyMap_getAny_2_SBTest {

    @Test
    public void testGetAny() throws Exception {
        // Create a KeyMap instance that will hold the 'any' map
        KeyMap<String> parent = new KeyMap<>();

        // Create the expected 'any' map
        KeyMap<String> expectedAny = new KeyMap<>();

        // Use reflection to inject the expected map into the private 'any' field
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(parent, expectedAny);

        // Invoke getAny() and verify it returns the injected map
        KeyMap<String> actualAny = parent.getAny();
        assertSame("getAny() should return the injected 'any' map", expectedAny, actualAny);
    }
}
