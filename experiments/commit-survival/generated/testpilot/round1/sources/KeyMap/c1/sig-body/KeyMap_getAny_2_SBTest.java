package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#getAny()}.
 */
public class KeyMap_getAny_2_SBTest {

    @Test
    public void testGetAny() throws Exception {
        // Create a KeyMap instance (the generic type is irrelevant for this test)
        KeyMap<String> keyMap = new KeyMap<>();

        // By default the internal 'any' field should be null
        assertNull("The 'any' field should be null before we set it", keyMap.getAny());

        // Create a mock KeyMap that we will inject as the 'any' field
        @SuppressWarnings("unchecked")
        KeyMap<String> anyMock = (KeyMap<String>) Mockito.mock(KeyMap.class);

        // Use reflection to set the private 'any' field
        Field anyField = KeyMap.class.getDeclaredField("any");
        anyField.setAccessible(true);
        anyField.set(keyMap, anyMock);

        // Verify that getAny() returns the exact instance we injected
        assertSame("getAny() should return the injected mock instance", anyMock, keyMap.getAny());
    }
}
