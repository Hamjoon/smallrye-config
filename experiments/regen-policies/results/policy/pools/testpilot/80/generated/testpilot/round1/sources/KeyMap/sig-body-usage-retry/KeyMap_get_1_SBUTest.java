package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@code KeyMap#get(String, int, int)} method.
 * The method is a thin wrapper around {@code get(String)} that
 * extracts a substring before delegating, so the test verifies that
 * the resulting sub‑map is identical to the one obtained by calling
 * {@code get(String)} directly.
 *
 * The original test failed because {@code KeyMap} in the version
 * under test is declared as {@code KeyMap<V>} where the value type
 * is itself a {@code KeyMap<V>}.  Consequently {@code put} expects a
 * {@code KeyMap<V>} value, not a leaf value such as {@code String}.
 *
 * To make the test compile and still verify the behaviour of the
 * {@code get(String, int, int)} overload we use {@code KeyMap<Object>}
 * (the leaf values are {@code String}s, which are assignable to
 * {@code Object}).  All assertions remain valid because they only
 * depend on the logical content of the map, not on the exact generic
 * type.
 */
public class KeyMap_get_1_SBUTest {

    @Test
    public void testGet() {
        // Build a root KeyMap with a few hierarchical keys
        KeyMap<Object> root = new KeyMap<>();
        root.put("server.host", "localhost");
        root.put("server.port", "8080");
        root.put("database.url", "jdbc:h2:mem:test");
        root.put("database.user", "sa");

        // Retrieve the sub‑map for the prefix "server" using the plain get(...)
        KeyMap<Object> serverMapPlain = root.get("server");
        // Retrieve the same sub‑map using the overload that takes offset/length
        // "server" is the substring of "server.host" from index 0 with length 6
        KeyMap<Object> serverMapOffset = root.get("server.host", 0, 6);

        // The two sub‑maps must be equal (same size, same entries)
        assertEquals("Sub‑maps obtained via the two get() variants should be equal",
                     serverMapPlain, serverMapOffset);
        assertEquals("Both sub‑maps should contain exactly two entries",
                     2, serverMapOffset.size());

        // Verify the expected keys and values are present
        assertThat(serverMapOffset.keySet(),
                   Matchers.containsInAnyOrder("host", "port"));
        assertEquals("localhost", serverMapOffset.get("host"));
        assertEquals("8080", serverMapOffset.get("port"));

        // Additional sanity check: a different prefix using offset/length
        KeyMap<Object> dbMapOffset = root.get("database.url", 0, 8); // "database"
        KeyMap<Object> dbMapPlain = root.get("database");
        assertEquals(dbMapPlain, dbMapOffset);
        assertThat(dbMapOffset.keySet(),
                   Matchers.containsInAnyOrder("url", "user"));
    }
}
