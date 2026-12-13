package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_removeRootValue_10_STest {

    @Test
    public void testRemoveRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // 1. When no root value is present, removeRootValue should return null
        assertNull("Expected null when removing non‑existent root value", map.removeRootValue());

        // 2. Insert a root value (the empty string is the canonical representation of the root)
        //    Use the dedicated API for setting the root value.
        map.putRootValue("rootValue");

        // Verify that the value is stored as the root value
        assertEquals("rootValue", map.getRootValue());

        // 3. Remove the root value and verify the returned value matches what was stored
        String removed = map.removeRootValue();
        assertEquals("rootValue", removed);

        // 4. After removal, the root should no longer be present
        assertNull("Root value should be absent after removal", map.getRootValue());

        // 5. Subsequent calls should continue to return null
        assertNull("Subsequent removal should still return null", map.removeRootValue());
    }
}
