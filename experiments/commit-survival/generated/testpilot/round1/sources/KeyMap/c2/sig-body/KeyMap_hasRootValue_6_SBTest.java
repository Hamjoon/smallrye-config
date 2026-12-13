package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_hasRootValue_6_SBTest {

    @Test
    public void testHasRootValue() throws Exception {
        // Create a fresh KeyMap instance (uses the default constructor)
        KeyMap keyMap = new KeyMap();

        // Access the private static NO_VALUE field
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object noValue = noValueField.get(null);

        // Access the private rootValue field
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);

        // 1. When rootValue == NO_VALUE, hasRootValue() must return false
        rootValueField.set(keyMap, noValue);
        assertFalse("hasRootValue() should be false when rootValue equals NO_VALUE", keyMap.hasRootValue());

        // 2. When rootValue is any other object, hasRootValue() must return true
        rootValueField.set(keyMap, "someValue");
        assertTrue("hasRootValue() should be true when rootValue is not NO_VALUE", keyMap.hasRootValue());
    }
}
