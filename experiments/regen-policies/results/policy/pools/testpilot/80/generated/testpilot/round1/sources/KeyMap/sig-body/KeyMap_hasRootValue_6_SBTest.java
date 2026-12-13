package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_hasRootValue_6_SBTest {

    @Test
    public void testHasRootValue() throws Exception {
        // Create a fresh KeyMap – by default it should have no root value.
        KeyMap keyMap = new KeyMap();

        // The default state must report that there is no root value.
        assertFalse("Root value should be absent initially", keyMap.hasRootValue());

        // Use reflection to inject a non‑sentinel root value.
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        // The actual type of rootValue is Object, so a simple String works.
        rootValueField.set(keyMap, "myRootValue");

        // Now the map should report that a root value is present.
        assertTrue("Root value should be present after injection", keyMap.hasRootValue());
    }
}
