package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_putRootValue_11_STest {

    @Test
    public void testPutRootValue() {
        // Create a fresh KeyMap instance
        KeyMap<String> map = new KeyMap<>();

        // 1. The map is empty – putting a root value should return null (no previous value)
        String previous = map.putRootValue("rootValue");
        assertNull("The first call to putRootValue should return null", previous);

        // The root value must be reachable via the empty string key (the public Map API)
        assertEquals("rootValue", map.get(""));

        // 2. Replace the root value – the method must return the old value
        String oldRoot = map.putRootValue("newRootValue");
        assertEquals("The previous root value should be returned", "rootValue", oldRoot);
        assertEquals("The new root value must be stored", "newRootValue", map.get(""));

        // 3. Ensure that non‑root entries are unaffected
        // Use the dedicated method for leaf values – `putValue` – because `put`
        // is overloaded for inserting sub‑maps.
        map.putValue("some.key", "someValue");
        assertEquals("someValue", map.get("some.key"));
        // The root value should still be the one we set last
        assertEquals("newRootValue", map.get(""));
    }
}
