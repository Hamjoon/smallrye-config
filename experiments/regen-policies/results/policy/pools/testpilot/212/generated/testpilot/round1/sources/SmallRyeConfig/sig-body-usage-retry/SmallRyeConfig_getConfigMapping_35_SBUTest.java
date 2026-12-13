package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_35_SBUTest {

    // ----------------------------------------------------------------------
    // Config mapping definition used by the test
    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        Map<String, Alias> aliases();

        interface Alias {
            String host();

            int port();
        }
    }

    // ----------------------------------------------------------------------
    // A very small ConfigSource implementation backed by a Map
    // ----------------------------------------------------------------------
    private static class MapBackedConfigSource implements ConfigSource {
        private final Map<String, String> properties;
        private final String name;
        private final int ordinal;

        MapBackedConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.properties = new HashMap<>(properties);
            this.ordinal = ordinal;
        }

        @Override
        public Map<String, String> getProperties() {
            return Collections.unmodifiableMap(properties);
        }

        @Override
        public String getValue(String propertyName) {
            return properties.get(propertyName);
        }

        @Override
        public String getName() {
            return name;
        }

        @Override
        public int getOrdinal() {
            return ordinal;
        }

        @Override
        public Set<String> getPropertyNames() {
            return Collections.unmodifiableSet(properties.keySet());
        }
    }

    @Test
    public void testGetConfigMapping() {
        // ------------------------------------------------------------------
        // Prepare configuration data
        // ------------------------------------------------------------------
        Map<String, String> data = new HashMap<>();
        data.put("server.aliases.localhost.host", "localhost");
        data.put("server.aliases.localhost.port", "8080");
        data.put("server.aliases.prod.host", "prod.example.com");
        data.put("server.aliases.prod.port", "9090");

        // ------------------------------------------------------------------
        // Build a SmallRyeConfig instance that uses the map‑backed source
        // ------------------------------------------------------------------
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(new MapBackedConfigSource("test-source", data, 100))
                .build();

        // ------------------------------------------------------------------
        // Retrieve the mapping and verify the values
        // ------------------------------------------------------------------
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Config mapping must not be null", server);

        // Verify localhost alias
        Server.Alias localhost = server.aliases().get("localhost");
        assertNotNull("localhost alias must be present", localhost);
        assertEquals("localhost", localhost.host());
        assertEquals(8080, localhost.port());

        // Verify prod alias
        Server.Alias prod = server.aliases().get("prod");
        assertNotNull("prod alias must be present", prod);
        assertEquals("prod.example.com", prod.host());
        assertEquals(9090, prod.port());

        // Verify that a non‑existent alias returns null
        assertNull("non‑existent alias should be null", server.aliases().get("unknown"));
    }
}
