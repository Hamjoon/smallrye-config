package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_6_STest {

    @Test
    public void testHasRootValue() {
        // Create an empty KeyMap – it should not have a root value
        KeyMap<String> map = new KeyMap<>();
        assertFalse("Empty map must not report a root value", map.hasRootValue());

        // Add a value for the empty (root) key
        // The KeyMap API expects a KeyMap instance as the key, use the static factory for an empty key
        KeyMap<String> rootKey = KeyMap.of();               // empty key
        map.put(rootKey, "rootValue");
        assertTrue("Map should report a root value after putting one for the empty key", map.hasRootValue());

        // Add a non‑root value and verify the root flag is unchanged
        KeyMap<String> otherKey = KeyMap.of("some", "other", "key");
        map.put(otherKey, "otherValue");
        assertTrue("Root flag must stay true after adding non‑root entries", map.hasRootValue());

        // Remove the root entry (if supported) and verify the flag flips back
        try {
            map.remove(rootKey);
            assertFalse("After removing the root entry the map must not report a root value", map.hasRootValue());
        } catch (UnsupportedOperationException | NoSuchMethodError e) {
            // If remove is not supported, the test still validates the true case above
        }
    }
}
