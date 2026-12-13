package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_STest {

    @Test
    public void testFind() {
        // Prepare a KeyMap with a couple of entries
        KeyMap<String> map = new KeyMap<>();
        map.put("foo.bar", "baz");
        map.put("alpha", "beta");

        // 1️⃣  Verify that an existing hierarchical key is found
        NameIterator existing = new NameIterator("foo.bar");
        String found = map.find(existing);
        assertEquals("baz", found);

        // 2️⃣  Verify that a non‑existent key returns null
        NameIterator missing = new NameIterator("foo.qux");
        assertNull(map.find(missing));
    }
}
