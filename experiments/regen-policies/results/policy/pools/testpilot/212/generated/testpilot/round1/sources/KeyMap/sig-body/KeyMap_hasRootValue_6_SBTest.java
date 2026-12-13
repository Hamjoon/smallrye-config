package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#hasRootValue()}.
 */
public class KeyMap_hasRootValue_6_SBTest {

    @Test
    public void testHasRootValue() throws Exception {
        // Create a fresh KeyMap – by default it should have no root value.
        KeyMap map = new KeyMap();
        assertFalse("Initially hasRootValue() must be false", map.hasRootValue());

        // Use reflection to inject a non‑sentinel value into the private 'rootValue' field.
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        Object dummyValue = new Object();               // any non‑NO_VALUE object
        rootValueField.set(map, dummyValue);

        // After setting a real value the method must report true.
        assertTrue("After setting a real root value hasRootValue() must be true", map.hasRootValue());
    }
}
