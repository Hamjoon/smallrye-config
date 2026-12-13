package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_32_SUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        @WithDefault("8080")
        int port();

        @WithDefault("localhost")
        String host();

        Map<String, Alias> aliases();
    }

    public interface Alias {
        String url();
    }

    @Test
    public void testGetConfigMapping() {
        // Set system properties that will be picked up by the default config sources
        System.setProperty("server.port", "9090");
        System.setProperty("server.host", "example.com");
        System.setProperty("server.aliases.localhost.url", "http://localhost");
        System.setProperty("server.aliases.any.url", "http://any");

        try {
            // Build a SmallRyeConfig that reads the system properties and registers the mapping
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()
                    .withMapping(Server.class)   // <-- register the config mapping
                    .build();

            // Retrieve the config mapping
            Server server = config.getConfigMapping(Server.class);
            assertNotNull("Config mapping should not be null", server);

            // Verify simple properties
            assertEquals("Port should be read from system property", 9090, server.port());
            assertEquals("Host should be read from system property", "example.com", server.host());

            // Verify map entries
            Map<String, Alias> aliases = server.aliases();
            assertNotNull("Aliases map should not be null", aliases);
            assertEquals("There should be exactly two alias entries", 2, aliases.size());

            Alias localhostAlias = aliases.get("localhost");
            assertNotNull("Alias for 'localhost' should exist", localhostAlias);
            assertEquals("URL for 'localhost' alias is incorrect",
                    "http://localhost", localhostAlias.url());

            Alias anyAlias = aliases.get("any");
            assertNotNull("Alias for 'any' should exist", anyAlias);
            assertEquals("URL for 'any' alias is incorrect",
                    "http://any", anyAlias.url());
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("server.port");
            System.clearProperty("server.host");
            System.clearProperty("server.aliases.localhost.url");
            System.clearProperty("server.aliases.any.url");
        }
    }
}
