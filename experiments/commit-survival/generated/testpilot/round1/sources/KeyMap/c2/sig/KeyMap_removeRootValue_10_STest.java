package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_removeRootValue_10_STest {

    @Test
    public void testRemoveRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root value has been set, removeRootValue() should return null
        assertNull("removeRootValue() should return null if no root value is present", map.removeRootValue());

        // 2. Set a root value using the public API
        String rootValue = "theRootValue";
        map.putRootValue(rootValue);

        // 3. removeRootValue() must return the previously stored value
        String removed = map.removeRootValue();
        assertEquals("removeRootValue() should return the value that was stored at the root", rootValue, removed);

        // 4. After removal, the root value must no longer be present
        assertNull("After removal, getRootValue() should return null", map.getRootValue());

        // 5. Subsequent calls to removeRootValue() must continue to return null
        assertNull("Subsequent removeRootValue() calls should return null", map.removeRootValue());
    }
}
