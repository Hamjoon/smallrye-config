package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class KeyMap_getRootValueOrDefault_8_SBTest {

    @Test
    public void testGetRootValueOrDefault() throws Exception {
        // Create a KeyMap instance with no root value (the default state)
        KeyMap<String> map = new KeyMap<>();

        // 1. When the root value is the sentinel NO_VALUE, the supplied default should be returned
        String defaultVal = "default-value";
        assertEquals("When root is NO_VALUE the default must be returned",
                defaultVal, map.getRootValueOrDefault(defaultVal));

        // 2. Inject a concrete root value via reflection and verify it is returned instead of the default
        Field rootField = KeyMap.class.getDeclaredField("rootValue");
        rootField.setAccessible(true);
        String injectedRoot = "injected-root";
        rootField.set(map, injectedRoot);

        assertEquals("When a concrete root value is present it must be returned",
                injectedRoot, map.getRootValueOrDefault(defaultVal));
    }
}
