package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Prepare a KeyMap that can hold arbitrary values (including Strings)
        KeyMap<Object> map = new KeyMap<>();

        // Populate the map with hierarchical and simple keys
        map.put("foo.bar", "baz");
        map.put("alpha", "beta");

        // 1️⃣ Verify that an existing hierarchical key is found
        NameIterator existing = new NameIterator("foo.bar");
        String found = (String) map.find(existing);
        assertEquals("baz", found);

        // 2️⃣ Verify that a non‑existent key returns null
        NameIterator missing = new NameIterator("foo.qux");
        assertNull(map.find(missing));
    }
}
