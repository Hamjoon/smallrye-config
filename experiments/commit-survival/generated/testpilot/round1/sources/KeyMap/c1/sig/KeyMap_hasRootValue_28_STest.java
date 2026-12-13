package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;
import java.util.Collections;

/**
 * Tests for {@link KeyMap#hasRootValue(Iterable)}.
 */
public class KeyMap_hasRootValue_28_STest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap and populate it with a root entry and a nested entry.
        KeyMap<String, String> map = new KeyMap<>();
        map.put("root", "rootValue");               // root entry
        map.put("root.child", "childValue");        // nested entry

        // The root of the supplied key path is "root", which has a value → true.
        assertTrue("Expected true when the root key has a value",
                map.hasRootValue(Arrays.asList("root", "child", "grand")));

        // The root of this path is "missing", which is not present in the map → false.
        assertFalse("Expected false when the root key has no value",
                map.hasRootValue(Arrays.asList("missing", "child")));

        // An empty iterable has no root; the method should return false.
        assertFalse("Expected false for an empty iterable",
                map.hasRootValue(Collections.emptyList()));
    }
}
