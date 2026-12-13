package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a root key and a nested key
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "rootFoo");
        map.put("foo.bar", "barValue");
        map.put("alpha.beta.gamma", "deepValue");

        // The root value for a nested key should be the value stored under the first segment
        assertEquals("rootFoo", map.findRootValue("foo.bar"));
        // When the root segment itself is queried, the same value should be returned
        assertEquals("rootFoo", map.findRootValue("foo"));
        // If the root segment does not exist, the method must return null
        assertNull(map.findRootValue("nonexistent.key"));
        // For a deeper hierarchy, the root is still the first segment ("alpha")
        // Since we never stored a value for "alpha", the result must be null
        assertNull(map.findRootValue("alpha.beta.gamma"));
    }
}
