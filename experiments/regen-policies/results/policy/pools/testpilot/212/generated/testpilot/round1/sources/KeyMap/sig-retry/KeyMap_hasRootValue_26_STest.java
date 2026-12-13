package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap and populate it with a mix of root and nested keys
        KeyMap map = new KeyMap();

        // NOTE: To register a root value the key must end with a dot.
        // The library stores the root value under an empty segment inside the nested map.
        map.put("foo.", "rootValue");          // direct root entry (note the trailing dot)
        map.put("foo.bar", "nestedValue");    // nested under the same root
        map.put("baz.qux", "anotherNested");  // nested under a different root
        map.put("empty.", "trailingDot");     // edge‑case key with trailing dot

        // The root key "foo" has an associated value, so hasRootValue should be true
        assertTrue("Expected root value for key 'foo'", map.hasRootValue("foo"));

        // The key "baz" does not have a direct value (only a nested one), so false
        assertFalse("Did not expect root value for key 'baz'", map.hasRootValue("baz"));

        // A completely unknown key should also return false
        assertFalse("Did not expect root value for unknown key", map.hasRootValue("unknown"));

        // An empty string is not a valid root key; the method should return false
        assertFalse("Did not expect root value for empty path", map.hasRootValue(""));

        // Verify that a key with a trailing dot is treated as a distinct root entry
        assertTrue("Expected root value for key 'empty.'", map.hasRootValue("empty."));
    }
}
