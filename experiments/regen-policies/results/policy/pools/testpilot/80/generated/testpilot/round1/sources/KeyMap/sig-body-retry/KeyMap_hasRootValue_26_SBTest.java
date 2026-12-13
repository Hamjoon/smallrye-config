package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_26_SBTest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap and populate it with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();

        // Use the API that stores a value for a given (possibly hierarchical) key
        map.putValue("foo", "rootValue");
        map.putValue("foo.bar", "childValue");
        map.putValue("baz.qux.quux", "deepValue");

        // The exact keys that were added must report a root value
        assertTrue("Root key 'foo' should have a root value", map.hasRootValue("foo"));
        assertTrue("Nested key 'foo.bar' should have a root value", map.hasRootValue("foo.bar"));
        assertTrue("Deep key 'baz.qux.quux' should have a root value", map.hasRootValue("baz.qux.quux"));

        // Keys that were not added must not report a root value
        assertFalse("Non‑existent sibling 'foo.baz' should not have a root value", map.hasRootValue("foo.baz"));
        assertFalse("Partial path 'baz.qux' should not have a root value", map.hasRootValue("baz.qux"));
        assertFalse("Completely unrelated key 'unknown' should not have a root value", map.hasRootValue("unknown"));
        assertFalse("Empty path should not have a root value", map.hasRootValue(""));
    }
}
