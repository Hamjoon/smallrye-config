package io.smallrye.config;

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
        // The {@code put} method of {@link KeyMap} expects a single String key,
        // so we store the keys in dot‑separated form.
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "rootFoo");
        map.put("foo.bar", "nestedBar");

        // The map contains a value directly at the key ["foo"]
        assertTrue("Expected root value for ['foo']",
                map.hasRootValue(Arrays.asList("foo")));

        // The map also contains a value directly at the key ["foo","bar"]
        assertTrue("Expected root value for ['foo','bar']",
                map.hasRootValue(Arrays.asList("foo", "bar")));

        // No value has been stored for the key ["foo","baz"], so hasRootValue must be false
        assertFalse("Did not expect root value for ['foo','baz']",
                map.hasRootValue(Arrays.asList("foo", "baz")));

        // An empty iterable represents the top‑level root; we have not stored a value for it
        assertFalse("Did not expect root value for empty key",
                map.hasRootValue(Collections.emptyList()));
    }
}
