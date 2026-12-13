package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_hasRootValue_27_STest {

    @Test
    public void testHasRootValue() {
        // Create a fresh KeyMap instance
        KeyMap map = new KeyMap();

        // Insert a value that lives at the root of the map
        map.put("rootKey", "rootValue");

        // Verify that hasRootValue returns true for the existing root key
        NameIterator existing = new NameIterator("rootKey");
        assertTrue("hasRootValue should return true for an existing root key",
                map.hasRootValue(existing));

        // Verify that hasRootValue returns false for a key that is not present
        NameIterator missing = new NameIterator("missingKey");
        assertFalse("hasRootValue should return false for a missing key",
                map.hasRootValue(missing));
    }
}
