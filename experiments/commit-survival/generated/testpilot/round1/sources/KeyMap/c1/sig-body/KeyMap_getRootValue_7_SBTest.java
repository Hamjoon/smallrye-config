package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_getRootValue_7_SBTest {

    @Test
    public void testGetRootValue() {
        // Create an empty KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root value has been set, getRootValue() should return null
        assertNull("Root value should be null when not set", map.getRootValue());

        // 2. Set a root value using the empty string as the key (the convention used by KeyMap)
        map.put("", "theRoot");

        // 3. After setting, getRootValue() must return the value we stored
        assertEquals("theRoot", map.getRootValue());

        // 4. getRootValueOrDefault(null) should behave the same as getRootValue()
        assertEquals(map.getRootValue(), map.getRootValueOrDefault(null));

        // 5. getRootValueOrDefault should return the supplied default when no root value is present
        KeyMap<Integer> intMap = new KeyMap<>();
        assertEquals(Integer.valueOf(42), intMap.getRootValueOrDefault(42));
    }
}
