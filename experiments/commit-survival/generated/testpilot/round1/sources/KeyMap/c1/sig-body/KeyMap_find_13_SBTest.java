package io.smallrye.config;

import io.smallrye.config.KeyMap;
import io.smallrye.config.NameIterator;
import org.junit.Test;

import static org.junit.Assert.*;

public class KeyMap_find_13_SBTest {

    @Test
    public void testFind() {
        // -----------------------------------------------------------------
        // Build a simple key‑map hierarchy:
        //   database.username -> "admin"
        //   database.password -> "secret"
        // -----------------------------------------------------------------
        KeyMap<String> root = new KeyMap<>();

        // The KeyMap API provides a `put(NameIterator, V)` method that
        // stores a value under the hierarchical name represented by the
        // NameIterator.
        root.put(new NameIterator("database.username"), "admin");
        root.put(new NameIterator("database.password"), "secret");

        // -----------------------------------------------------------------
        // 1) Find a node that exists – the full key "database.username".
        //    The returned node must be non‑null and its stored value must
        //    match the one we inserted.
        // -----------------------------------------------------------------
        KeyMap<String> usernameNode = root.find(new NameIterator("database.username"));
        assertNotNull("The node for 'database.username' should be found", usernameNode);
        assertEquals("The value stored under 'database.username' is incorrect",
                     "admin", usernameNode.getValue());

        // -----------------------------------------------------------------
        // 2) Find a node that does NOT exist – e.g. "database.url".
        //    The method should return null for unknown paths.
        // -----------------------------------------------------------------
        KeyMap<String> missingNode = root.find(new NameIterator("database.url"));
        assertNull("A non‑existent key should result in a null node", missingNode);
    }
}
