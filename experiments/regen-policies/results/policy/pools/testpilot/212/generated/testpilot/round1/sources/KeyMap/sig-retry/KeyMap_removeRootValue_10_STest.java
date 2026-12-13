package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_removeRootValue_10_STest {

    @Test
    public void testRemoveRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root value is present, removeRootValue should return null
        assertNull("removeRootValue should return null when no root value exists", map.removeRootValue());

        // 2. Add a root value using the public API
        map.putRootValue("rootValue");

        // Verify that the root value is stored correctly
        assertEquals("Root value should be stored", "rootValue", map.getRootValue());

        // 3. Remove the root value and verify the returned value
        String removed = map.removeRootValue();
        assertEquals("removeRootValue should return the previously stored root value", "rootValue", removed);

        // After removal, the root value must be gone
        assertNull("Root value should be null after removal", map.getRootValue());

        // 4. Ensure that normal key handling still works after root removal
        // Use putValue to store a leaf value (the generic put method expects a nested KeyMap)
        map.putValue("a.b", "value1");
        assertEquals("value1", map.get("a.b"));

        // 5. Subsequent calls to removeRootValue should continue to return null
        assertNull("Subsequent removeRootValue calls should still return null", map.removeRootValue());
    }
}
