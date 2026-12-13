package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingLoader#getConfigMapping(Class)}.
 */
public class ConfigMappingLoader_getConfigMapping_2_SBUTest {

    /**
     * Simple config‑mapping interface used for the test.
     * The {@code prefix} is arbitrary – the default configuration is empty,
     * therefore the mapping will resolve to default values (empty collections, {@code null}s, etc.).
     */
    @ConfigMapping(prefix = "server")
    public interface Server {
        /**
         * Returns a map of aliases. In an empty configuration this map must be non‑null
         * but empty.
         */
        Map<String, Alias> aliases();

        /** Nested config‑mapping type. */
        interface Alias {
            String host();

            int port();
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    public void testGetConfigMapping() {
        // Obtain the config‑mapping implementation for the {@code Server} interface.
        // The loader returns a {@link ConfigMapping} instance; we cast it to the
        // desired mapping interface.
        Server server = (Server) ConfigMappingLoader.getConfigMapping(Server.class);

        // The loader must never return {@code null}.
        assertNotNull("ConfigMappingLoader returned null", server);

        // The returned object must implement the requested interface.
        assertTrue("Returned object does not implement Server", server instanceof Server);

        // The mapping should provide a non‑null (but empty) map for the {@code aliases} method,
        // because the default configuration contains no entries for the {@code server.aliases.*} keys.
        Map<String, Server.Alias> aliases = server.aliases();
        assertNotNull("aliases() returned null", aliases);
        assertTrue("aliases() should be empty for an empty configuration", aliases.isEmpty());
    }
}
