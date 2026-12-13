package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_25_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a simple entry
        KeyMap<String> map = new KeyMap<>();
        map.put("foo", "bar");

        // 1. When the NameIterator points to an existing key, the value should be returned
        NameIterator iteratorForExistingKey = new NameIterator("foo");
        String foundValue = map.findRootValue(iteratorForExistingKey);
        assertEquals("bar", foundValue);

        // 2. When the NameIterator points to a non‑existent key, the method should return null
        NameIterator iteratorForMissingKey = new NameIterator("baz");
        String missingValue = map.findRootValue(iteratorForMissingKey);
        assertNull(missingValue);
    }
}
