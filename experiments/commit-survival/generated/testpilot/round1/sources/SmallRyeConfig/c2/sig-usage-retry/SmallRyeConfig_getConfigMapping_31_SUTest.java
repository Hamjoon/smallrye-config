package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.ConfigMapping;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_SUTest {

    // -----------------------------------------------------------------------
    // Config mapping used for the test
    // -----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        int port();

        Map<String, Alias> aliases();

        interface Alias {
            String host();

            int port();
        }
    }

    @Test
    public void testGetConfigMapping() {
        // -------------------------------------------------------------------
        // Prepare a simple map‑based config source
        // -------------------------------------------------------------------
        Map<String, String> props = new HashMap<>();
        props.put("server.port", "8080");
        props.put("server.aliases.localhost.host", "127.0.0.1");
        props.put("server.aliases.localhost.port", "80");
        // a second alias to prove map handling
        props.put("server.aliases.prod.host", "prod.example.com");
        props.put("server.aliases.prod.port", "443");

        // -------------------------------------------------------------------
        // Build a SmallRyeConfig instance that contains the map source
        // -------------------------------------------------------------------
        ConfigSource mapSource = new ConfigSource() {
            @Override
            public Map<String, String> getProperties() {
                return props;
            }

            @Override
            public String getValue(String key) {
                return props.get(key);
            }

            @Override
            public String getName() {
                return "test-map";
            }

            @Override
            public int getOrdinal() {
                // default ordinal for user‑provided sources
                return 100;
            }
        };

        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .build();

        // -------------------------------------------------------------------
        // Retrieve the mapping and verify its content
        // -------------------------------------------------------------------
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Config mapping must not be null", server);

        // simple property
        assertEquals("Port must be read from config source", 8080, server.port());

        // map of aliases – must contain the two entries we added
        Map<String, Server.Alias> aliases = server.aliases();
        assertNotNull("Aliases map must not be null", aliases);
        assertEquals("There must be exactly two aliases", 2, aliases.size());

        Server.Alias localhost = aliases.get("localhost");
        assertNotNull("Alias 'localhost' must be present", localhost);
        assertEquals("localhost.host", "127.0.0.1", localhost.host());
        assertEquals("localhost.port", 80, localhost.port());

        Server.Alias prod = aliases.get("prod");
        assertNotNull("Alias 'prod' must be present", prod);
        assertEquals("prod.host", "prod.example.com", prod.host());
        assertEquals("prod.port", 443, prod.port());

        // non‑existent key must return null (the map implementation used by
        // SmallRyeConfig returns null for missing entries)
        assertNull("Missing alias must be null", aliases.get("missing"));
    }
}
