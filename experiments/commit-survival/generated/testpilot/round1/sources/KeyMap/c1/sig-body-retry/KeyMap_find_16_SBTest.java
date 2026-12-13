package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

/**
 * Tests for {@link KeyMap#find(Iterable)}.
 */
public class KeyMap_find_16_SBTest {

    @Test
    public void testFind() {
        // Create a root KeyMap and populate it with a hierarchical structure
        KeyMap<String> root = new KeyMap<>();

        // Keys are dot‑separated strings – the API of {@link KeyMap} expects a String key,
        // not a List.  We therefore join the path elements with a dot.
        root.put(String.join(".", Arrays.asList("server", "port")), "8080");
        root.put(String.join(".", Arrays.asList("server", "host")), "localhost");
        root.put(String.join(".", Arrays.asList("client", "timeout")), "30s");

        // Find the sub‑map for the prefix "server"
        KeyMap<String> serverMap = root.find(Arrays.asList("server"));
        assertNotNull("The sub‑map for 'server' must not be null", serverMap);

        // The sub‑map should contain the entries that were added under the "server" prefix
        assertEquals("8080", serverMap.get("port"));
        assertEquals("localhost", serverMap.get("host"));

        // The sub‑map must not contain entries that belong to a different branch
        assertNull("The 'server' sub‑map must not contain 'client' entries",
                serverMap.get("timeout"));

        // Asking for a non‑existent branch should return an empty (but non‑null) map
        KeyMap<String> missingMap = root.find(Arrays.asList("nonexistent"));
        assertNotNull("find on a missing branch should return a non‑null map", missingMap);
        assertTrue("The map for a missing branch should be empty", missingMap.isEmpty());
    }
}
