package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#getAny()}.
 */
public class KeyMap_getAny_2_SBTest {

    @Test
    public void testGetAny() throws Exception {
        // Create a KeyMap instance (using the default constructor)
        KeyMap<String> map = new KeyMap<>();

        // 1. When the internal 'any' field is null, getAny() should return null.
        // Use reflection to ensure the field is null (it should be by default, but we set it explicitly).
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(map, null);
        assertNull("getAny() should return null when the internal any field is null", map.getAny());

        // 2. When the internal 'any' field is set to a concrete KeyMap, getAny() must return that instance.
        KeyMap<String> anyMap = new KeyMap<>();
        anyField.set(map, anyMap);
        assertSame("getAny() should return the exact instance stored in the internal any field",
                anyMap, map.getAny());
    }
}
