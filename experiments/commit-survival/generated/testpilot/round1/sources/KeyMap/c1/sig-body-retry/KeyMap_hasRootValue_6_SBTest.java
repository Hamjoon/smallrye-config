package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_hasRootValue_6_SBTest {

    @Test
    public void testHasRootValue() throws Exception {
        // Create a fresh KeyMap instance with a concrete type argument
        KeyMap<Object> map = new KeyMap<>();

        // Access the private static final NO_VALUE field
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // Access the private instance field that stores the root value
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);

        // 1. When rootValue is NO_VALUE the method must return false
        rootValueField.set(map, NO_VALUE);
        assertFalse("hasRootValue() should return false when rootValue is NO_VALUE", map.hasRootValue());

        // 2. When rootValue is any other object the method must return true
        rootValueField.set(map, "someRootValue");
        assertTrue("hasRootValue() should return true when rootValue is set to a non‑NO_VALUE object", map.hasRootValue());
    }
}
