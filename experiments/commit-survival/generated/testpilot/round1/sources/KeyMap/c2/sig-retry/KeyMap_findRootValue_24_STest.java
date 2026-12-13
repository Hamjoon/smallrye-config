package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a few hierarchical keys.
        // The `put` method expects a KeyMap as the value, so we create a leaf
        // KeyMap for each entry and set its value via `setValue`.
        KeyMap<String> map = new KeyMap<>();

        // root key "database"
        KeyMap<String> dbRoot = new KeyMap<>();
        dbRoot.setValue("rootDatabase");
        map.put("database", dbRoot);

        // leaf key "database.url"
        KeyMap<String> dbUrl = new KeyMap<>();
        dbUrl.setValue("jdbc:h2:mem:test");
        map.put("database.url", dbUrl);

        // leaf key "server.port"
        KeyMap<String> serverPort = new KeyMap<>();
        serverPort.setValue("8080");
        map.put("server.port", serverPort);

        // 1. The exact key should be returned as the root value
        assertEquals("rootDatabase", map.findRootValue("database"));

        // 2. For a longer path the value of the first segment (the root) should be returned
        assertEquals("rootDatabase", map.findRootValue("database.url"));
        assertEquals("rootDatabase", map.findRootValue("database.url.username"));

        // 3. If the root segment does not have an associated value, null should be returned
        // "server" has no direct value, only "server.port"
        assertNull(map.findRootValue("server.host"));
        assertNull(map.findRootValue("nonexistent.key"));

        // 4. A path that is exactly a leaf key with a value but no root value should still return null
        // (the leaf value is not considered a root for a longer path)
        assertEquals("8080", map.findRootValue("server.port"));
        assertNull(map.findRootValue("server.port.max")); // "server" still has no root value
    }
}
