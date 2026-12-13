package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_SBTest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap that maps a root key to another KeyMap (the value type is KeyMap<String>)
        KeyMap<String> map = new KeyMap<>();

        // root entry for "foo"
        KeyMap<String> fooRoot = new KeyMap<>();
        fooRoot.put("value", "rootValue");
        map.put("foo", fooRoot);

        // nested entry for "foo.bar"
        KeyMap<String> fooBar = new KeyMap<>();
        fooBar.put("value", "nestedValue");
        map.put("foo.bar", fooBar);

        // another nested entry for "baz.qux"
        KeyMap<String> bazQux = new KeyMap<>();
        bazQux.put("value", "anotherValue");
        map.put("baz.qux", bazQux);

        // The root value for a nested path should be the KeyMap stored under the first segment
        assertSame(fooRoot, map.findRootValue("foo.bar"));
        assertSame(fooRoot, map.findRootValue("foo.bar.baz"));

        // When the path itself is a root key, the same KeyMap should be returned
        assertSame(fooRoot, map.findRootValue("foo"));

        // If there is no root entry for the first segment, the method should return null
        assertNull(map.findRootValue("unknown.segment"));
        assertNull(map.findRootValue("baz.qux.quux")); // "baz" has no root entry, only "baz.qux"
    }
}
