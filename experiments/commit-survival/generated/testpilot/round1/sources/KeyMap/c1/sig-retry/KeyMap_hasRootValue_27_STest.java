package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_27_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Add a key that represents a root value
        map.put("foo", "rootFoo");

        // Add a deeper key whose first segment does NOT have a root value
        map.put("baz.qux", "valueBazQux");

        // 1️⃣  NameIterator that points exactly to the root entry we added
        KeyMap.NameIterator niExactRoot = new KeyMap.NameIterator("foo");
        assertTrue("hasRootValue should be true for an exact root key", map.hasRootValue(niExactRoot));

        // 2️⃣  NameIterator that starts with a segment that has a root value (foo.bar)
        KeyMap.NameIterator niStartsWithRoot = new KeyMap.NameIterator("foo.bar");
        assertTrue("hasRootValue should be true when the first segment has a root value", map.hasRootValue(niStartsWithRoot));

        // 3️⃣  NameIterator whose first segment lacks a root value (baz.qux)
        KeyMap.NameIterator niNoRoot = new KeyMap.NameIterator("baz.qux");
        assertFalse("hasRootValue should be false when the first segment lacks a root value", map.hasRootValue(niNoRoot));
    }
}
