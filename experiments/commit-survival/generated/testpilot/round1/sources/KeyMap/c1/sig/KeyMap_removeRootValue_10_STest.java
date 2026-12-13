package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;

import static org.junit.Assert.*;

public class KeyMap_removeRootValue_10_STest {

    @Test
    public void testRemoveRootValue() {
        // Create a KeyMap instance for String values
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root value has been set, removeRootValue should return null
        assertNull("removeRootValue should return null when no root value is present",
                map.removeRootValue());

        // 2. Set a root value
        String rootValue = "root";
        map.putRootValue(rootValue);

        // 3. removeRootValue should return the previously stored root value
        String removed = map.removeRootValue();
        assertEquals("removeRootValue should return the previously stored root value", rootValue, removed);

        // 4. After removal, the root value should no longer be present
        assertNull("After removal, removeRootValue should again return null",
                map.removeRootValue());

        // 5. The map should not contain the root value any more
        assertNull("getRootValue should be null after removal", map.getRootValue());
    }
}
