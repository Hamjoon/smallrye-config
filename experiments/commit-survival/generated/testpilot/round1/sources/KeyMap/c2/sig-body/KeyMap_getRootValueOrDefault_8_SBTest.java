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
        // Create a raw KeyMap instance (the concrete type is not important for this test)
        KeyMap<?, ?> map = new KeyMap<>();

        // Access the private static NO_VALUE sentinel
        Field noValueField = KeyMap.class.getDeclaredField("NO_VALUE");
        noValueField.setAccessible(true);
        Object NO_VALUE = noValueField.get(null);

        // Access the private instance field that holds the root value
        Field rootValueField = KeyMap.class.getDeclaredField("rootValue");
        rootValueField.setAccessible(true);

        // 1. When the root value is the NO_VALUE sentinel, the default should be returned
        rootValueField.set(map, NO_VALUE);
        String defaultWhenNoRoot = "default-when-no-root";
        assertEquals("When rootValue is NO_VALUE the supplied default must be returned",
                defaultWhenNoRoot,
                map.getRootValueOrDefault(defaultWhenNoRoot));

        // 2. When the root value is a concrete value, that value must be returned (ignoring the default)
        String actualRoot = "actual-root-value";
        rootValueField.set(map, actualRoot);
        String defaultWhenRootPresent = "default-ignored";
        assertEquals("When rootValue is set the method must return the root value, not the default",
                actualRoot,
                map.getRootValueOrDefault(defaultWhenRootPresent));
    }
}
