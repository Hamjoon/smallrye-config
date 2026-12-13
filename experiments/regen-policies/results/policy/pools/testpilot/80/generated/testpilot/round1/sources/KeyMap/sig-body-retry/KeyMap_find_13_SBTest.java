package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_find_13_SBTest {

    @Test
    public void testFind() {
        // Create a root KeyMap and populate it with a hierarchical key
        KeyMap<String> root = new KeyMap<>();

        // Build the hierarchy foo -> bar and set the value "baz" on the leaf node
        KeyMap<String> fooNode = root.put("foo", new KeyMap<>());
        KeyMap<String> barNode = fooNode.put("bar", new KeyMap<>());
        barNode.setValue("baz");

        // 1. Verify that an existing hierarchical key is found
        NameIterator existing = new NameIterator("foo.bar");
        KeyMap<String> found = root.find(existing);
        assertNotNull("The existing key should be found", found);
        assertEquals("The value associated with the key should be returned", "baz", found.getValue());

        // 2. Verify that a non‑existing hierarchical key returns null
        NameIterator missing = new NameIterator("foo.qux");
        KeyMap<String> notFound = root.find(missing);
        assertNull("A missing key should result in a null return", notFound);
    }
}
