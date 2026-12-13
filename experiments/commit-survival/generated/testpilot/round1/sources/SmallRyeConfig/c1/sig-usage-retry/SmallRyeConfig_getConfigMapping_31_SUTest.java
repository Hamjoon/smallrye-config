package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

import static org.junit.Assert.*;

public class SmallRyeConfig_getConfigMapping_31_SUTest {

    @Test
    public void testGetConfigMapping() {
        // Prepare a simple map‑backed ConfigSource
        Map<String, String> props = new HashMap<>();
        props.put("server.host", "example.com");
        props.put("server.port", "9090");

        ConfigSource source = new ConfigSource() {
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
                return "test-source";
            }

            @Override
            public int getOrdinal() {
                return 100;
            }

            // Required for newer ConfigSource API
            @Override
            public Set<String> getPropertyNames() {
                return props.keySet();
            }
        };

        // Build a SmallRyeConfig that only contains our test source
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(source)
                .build();

        // Retrieve the config mapping
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Config mapping should not be null", server);
        assertEquals("example.com", server.host());
        assertEquals(9090, server.port());
    }

    // Simple config‑mapping interface used by the test
    @ConfigMapping(prefix = "server")
    public interface Server {
        @WithDefault("localhost")
        String host();

        @WithDefault("8080")
        int port();
    }
}
