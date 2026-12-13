package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_SBTest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap instance and populate it with a root key and a nested key
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "rootValue");
        map.put("foo.bar", "nestedValue");
        map.put("alpha.beta.gamma", "deepValue");

        // The root value for a nested path should be the value associated with the first segment
        assertEquals("rootValue", map.findRootValue("foo.bar"));
        // When the path itself is a root key, the same value should be returned
        assertEquals("rootValue", map.findRootValue("foo"));
        // For a deeper hierarchy, the root is still the first segment ("alpha")
        assertEquals(null, map.findRootValue("alpha.beta.gamma")); // no entry for "alpha" itself
        // Adding an explicit root for "alpha" should make findRootValue return it
        map.put("alpha", "alphaRoot");
        assertEquals("alphaRoot", map.findRootValue("alpha.beta.gamma"));
        // Non‑existent root should yield null
        assertNull(map.findRootValue("nonexistent.key"));
    }
}
