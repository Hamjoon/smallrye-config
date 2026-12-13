package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_27_STest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap and populate it with a known key/value pair
        KeyMap map = new KeyMap();
        map.put("my.prop", "someValue");

        // NameIterator that points to the existing key – should return true
        NameIterator existing = new NameIterator("my.prop");
        assertTrue("hasRootValue should be true for an existing root key", map.hasRootValue(existing));

        // NameIterator that points to a non‑existing key – should return false
        NameIterator missing = new NameIterator("other.prop");
        assertFalse("hasRootValue should be false for a missing root key", map.hasRootValue(missing));
    }
}
