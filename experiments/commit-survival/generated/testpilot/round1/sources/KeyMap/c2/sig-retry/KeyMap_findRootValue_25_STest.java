package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_25_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a simple entry.
        // The KeyMap stores values in a hierarchical fashion, therefore we need to
        // create a child KeyMap for the key and set its value.
        KeyMap<String> map = new KeyMap<>();

        KeyMap<String> child = new KeyMap<>();
        child.setValue("bar");          // store the actual value
        map.put("foo", child);          // associate the child with the key "foo"

        // 1. When the NameIterator points to an existing key, the value should be returned.
        NameIterator iteratorForExistingKey = new NameIterator("foo");
        String foundValue = map.findRootValue(iteratorForExistingKey);
        assertEquals("bar", foundValue);

        // 2. When the NameIterator points to a non‑existent key, the method should return null.
        NameIterator iteratorForMissingKey = new NameIterator("baz");
        String missingValue = map.findRootValue(iteratorForMissingKey);
        assertNull(missingValue);
    }
}
