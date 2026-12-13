package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create an empty KeyMap – it should not have a root value.
        KeyMap<String> map = new KeyMap<>();
        assertFalse("Empty map must report no root value", map.hasRootValue());

        // Add a non‑root entry and verify the root is still absent.
        KeyMap<String> child = new KeyMap<>();
        child.setValue("value");
        map.put("some.key", child);
        assertFalse("Map with only non‑root entries must report no root value", map.hasRootValue());

        // Add a root entry (empty string as the key) and verify the method now returns true.
        // In KeyMap the root value is stored directly on the map, not as a child entry.
        map.setValue("rootValue");
        assertTrue("Map with a root entry must report a root value", map.hasRootValue());

        // Changing the root value should still keep hasRootValue() true.
        map.setValue("newRootValue");
        assertTrue("Map should still report a root value after updating it", map.hasRootValue());

        // Removing the root entry should revert the result to false.
        map.setValue(null);
        assertFalse("After removing the root entry, map must report no root value", map.hasRootValue());
    }
}
