package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_SBTest {

    @Test
    public void testGetRootValue() {
        // Create an anonymous subclass that overrides getRootValueOrDefault.
        // The overridden method returns a known value when the default is null,
        // allowing us to verify that getRootValue() simply delegates to it.
        KeyMap<String> map = new KeyMap<String>() {
            @Override
            public String getRootValueOrDefault(String defaultValue) {
                return defaultValue == null ? "rootValue" : defaultValue;
            }
        };

        // The getRootValue() method should return the value supplied by the
        // overridden getRootValueOrDefault(null) call.
        assertEquals("rootValue", map.getRootValue());
    }
}
