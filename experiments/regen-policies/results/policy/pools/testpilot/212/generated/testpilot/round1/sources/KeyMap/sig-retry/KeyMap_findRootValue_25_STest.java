package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_25_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a root entry and a deeper entry
        KeyMap<String> map = new KeyMap<>();
        // Use the correct API for inserting leaf values into a KeyMap
        map.putValue("my", "rootValue");          // root entry
        map.putValue("my.prop", "propValue");     // deeper entry

        // 1. When the iterator points exactly to the root key, the root value must be returned
        NameIterator exactRoot = new NameIterator("my");
        assertEquals("rootValue", map.findRootValue(exactRoot));

        // 2. When the iterator points to a deeper key, findRootValue should still return the
        //    value associated with the *first* segment (the root), i.e. "my"
        NameIterator deeper = new NameIterator("my.prop.nested");
        assertEquals("rootValue", map.findRootValue(deeper));

        // 3. If the first segment does not exist in the map, the method must return null
        NameIterator missingRoot = new NameIterator("unknown.segment");
        assertNull(map.findRootValue(missingRoot));
    }
}
