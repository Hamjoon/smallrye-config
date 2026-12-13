package io.smallrye.config;

import io.smallrye.config.KeyMap;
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
        List<String> pathPort = Arrays.asList("server", "port");
        List<String> pathHost = Arrays.asList("server", "host");
        List<String> pathTimeout = Arrays.asList("client", "timeout");

        root.put(pathPort, "8080");
        root.put(pathHost, "localhost");
        root.put(pathTimeout, "30s");

        // Find the sub‑map for the prefix "server"
        KeyMap<String> serverMap = root.find(Arrays.asList("server"));
        assertNotNull("The sub‑map for 'server' must not be null", serverMap);

        // The sub‑map should contain the entries that were added under the "server" prefix
        assertEquals("8080", serverMap.get(Arrays.asList("port")));
        assertEquals("localhost", serverMap.get(Arrays.asList("host")));

        // The sub‑map must not contain entries that belong to a different branch
        assertNull("The 'server' sub‑map must not contain 'client' entries",
                serverMap.get(Arrays.asList("timeout")));

        // Asking for a non‑existent branch should return an empty (but non‑null) map
        KeyMap<String> missingMap = root.find(Arrays.asList("nonexistent"));
        assertNotNull("find on a missing branch should return a non‑null map", missingMap);
        assertTrue("The map for a missing branch should be empty", missingMap.isEmpty());
    }
}
