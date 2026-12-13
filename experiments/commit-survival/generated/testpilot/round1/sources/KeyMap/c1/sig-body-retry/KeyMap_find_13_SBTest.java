package io.smallrye.config;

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

        // The current KeyMap API expects a plain String key for insertion.
        root.put("database.username", "admin");
        root.put("database.password", "secret");

        // -----------------------------------------------------------------
        // 1) Find a node that exists – the full key "database.username".
        //    The returned node must be non‑null and its stored value must
        //    match the one we inserted.
        // -----------------------------------------------------------------
        KeyMap<String> usernameNode = root.find("database.username");
        assertNotNull("The node for 'database.username' should be found", usernameNode);
        // The node stores the value directly; retrieve it with get().
        assertEquals("The value stored under 'database.username' is incorrect",
                     "admin", usernameNode.get());

        // -----------------------------------------------------------------
        // 2) Find a node that does NOT exist – e.g. "database.url".
        //    The method should return null for unknown paths.
        // -----------------------------------------------------------------
        KeyMap<String> missingNode = root.find("database.url");
        assertNull("A non‑existent key should result in a null node", missingNode);
    }
}
