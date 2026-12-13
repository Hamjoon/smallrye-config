package io.smallrye.config;

import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class KeyMap_hasRootValue_27_STest {

    @Test
    public void testHasRootValue() {
        // Create a KeyMap that stores String values
        KeyMap<String> map = new KeyMap<>();

        // Insert a root value for the key "foo"
        // KeyMap's put method expects a plain String key, not a NameIterator
        map.put("foo", "rootValue");

        // The iterator points exactly to the root key – should be true
        assertTrue("hasRootValue should be true for exact root key",
                map.hasRootValue(new NameIterator("foo")));

        // The iterator points to a sub‑key of the root – the root part ("foo") exists, so it should be true
        assertTrue("hasRootValue should be true when the root part of the iterator exists",
                map.hasRootValue(new NameIterator("foo.bar")));

        // The iterator points to a completely unrelated key – should be false
        assertFalse("hasRootValue should be false for a non‑existent root key",
                map.hasRootValue(new NameIterator("baz")));
    }
}
