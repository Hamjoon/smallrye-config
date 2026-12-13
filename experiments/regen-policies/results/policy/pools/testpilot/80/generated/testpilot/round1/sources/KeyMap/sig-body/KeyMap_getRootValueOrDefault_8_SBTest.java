package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#getRootValueOrDefault(Object)}.
 */
public class KeyMap_getRootValueOrDefault_8_SBTest {

    @Test
    public void testGetRootValueOrDefault() throws Exception {
        // Create a KeyMap instance (generic type String for simplicity)
        KeyMap<String> map = new KeyMap<>();

        // Access the private fields via reflection
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object noValueSentinel = noValueField.get(null);

        // Scenario 1: rootValue is a real value – should be returned, not the default
        rootValueField.set(map, "real-value");
        String result1 = map.getRootValueOrDefault("default-value");
        assertEquals("When rootValue is set, getRootValueOrDefault must return it", "real-value", result1);

        // Scenario 2: rootValue is the NO_VALUE sentinel – should fall back to the default
        rootValueField.set(map, noValueSentinel);
        String result2 = map.getRootValueOrDefault("default-value");
        assertEquals("When rootValue is NO_VALUE, getRootValueOrDefault must return the default",
                "default-value", result2);
    }
}
