package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_25_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a hierarchical key
        KeyMap map = new KeyMap();
        map.put("foo.bar", "baz");

        // 1. Verify that the value is found for an exact match
        NameIterator exactMatch = new NameIterator("foo.bar");
        String found = (String) map.findRootValue(exactMatch);
        assertEquals("baz", found);

        // 2. Verify that a non‑existent key returns null
        NameIterator missing = new NameIterator("foo.qux");
        assertNull(map.findRootValue(missing));

        // 3. Verify that a key that shares the same root but diverges later also returns null
        NameIterator differentTail = new NameIterator("foo.bar.baz");
        assertNull(map.findRootValue(differentTail));
    }
}
