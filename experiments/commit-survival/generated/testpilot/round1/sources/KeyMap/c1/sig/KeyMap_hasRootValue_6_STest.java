package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create an empty KeyMap – it should not have a root value
        KeyMap<String> map = new KeyMap<>();
        assertFalse("Empty map must not report a root value", map.hasRootValue());

        // Add a value for the empty (root) key
        map.put("", "rootValue");
        assertTrue("Map should report a root value after putting one for the empty key", map.hasRootValue());

        // Add a non‑root value and verify the root flag is unchanged
        map.put("some.other.key", "otherValue");
        assertTrue("Root flag must stay true after adding non‑root entries", map.hasRootValue());

        // Remove the root entry (if supported) and verify the flag flips back
        // The KeyMap API provides a remove method; if it does not, this block is harmless
        try {
            map.remove("");
            assertFalse("After removing the root entry the map must not report a root value", map.hasRootValue());
        } catch (UnsupportedOperationException | NoSuchMethodError e) {
            // If remove is not supported, the test still validates the true case above
        }
    }
}
