package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link KeyMap#getRootValueOrDefault(Object)}.
 */
public class KeyMap_getRootValueOrDefault_8_SBTest {

    @Test
    public void testGetRootValueOrDefault() throws Exception {
        // Create a KeyMap instance (generic type is irrelevant for the logic under test)
        // KeyMap has a single type parameter, so we use the raw type to avoid compile‑time generic issues.
        @SuppressWarnings("unchecked")
        KeyMap<String> map = new KeyMap<>();

        // Access the private fields via reflection
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // 1. When the root value is the sentinel NO_VALUE, the default should be returned
        rootValueField.set(map, NO_VALUE);
        String defaultWhenNoRoot = "defaultWhenNoRoot";
        assertEquals("When rootValue is NO_VALUE the default must be returned",
                defaultWhenNoRoot,
                map.getRootValueOrDefault(defaultWhenNoRoot));

        // 2. When the root value is a real value, that value should be returned (ignoring the default)
        String actualRoot = "actualRootValue";
        rootValueField.set(map, actualRoot);
        String defaultIgnored = "defaultIgnored";
        assertEquals("When rootValue is set the method must return it, not the default",
                actualRoot,
                map.getRootValueOrDefault(defaultIgnored));
    }
}
