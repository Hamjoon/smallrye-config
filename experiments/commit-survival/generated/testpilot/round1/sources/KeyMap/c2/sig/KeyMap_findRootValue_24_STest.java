package io.smallrye.config;

import io.smallrye.config.KeyMap;
import org.junit.Test;
import static org.junit.Assert.*;

public class KeyMap_findRootValue_24_STest {

    @Test
    public void testFindRootValue() {
        // Create a KeyMap and populate it with a few hierarchical keys
        KeyMap<String> map = new KeyMap<>();
        map.put("database", "rootDatabase");
        map.put("database.url", "jdbc:h2:mem:test");
        map.put("server.port", "8080");

        // 1. The exact key should be returned as the root value
        assertEquals("rootDatabase", map.findRootValue("database"));

        // 2. For a longer path the value of the first segment (the root) should be returned
        assertEquals("rootDatabase", map.findRootValue("database.url"));
        assertEquals("rootDatabase", map.findRootValue("database.url.username"));

        // 3. If the root segment does not have an associated value, null should be returned
        assertNull(map.findRootValue("server.host")); // "server" has no direct value, only "server.port"
        assertNull(map.findRootValue("nonexistent.key"));

        // 4. A path that is exactly a leaf key with a value but no root value should still return null
        // (the leaf value is not considered a root for a longer path)
        assertEquals("8080", map.findRootValue("server.port"));
        assertNull(map.findRootValue("server.port.max")); // "server" still has no root value
    }
}
