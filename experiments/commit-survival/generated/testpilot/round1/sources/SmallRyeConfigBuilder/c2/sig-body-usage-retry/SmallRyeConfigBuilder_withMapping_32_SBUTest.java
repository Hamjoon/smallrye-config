package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.MapConfigSource;   // <-- corrected import
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_32_SBUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        @WithDefault("8080")
        int port();

        String host();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple map‑based config source
        Map<String, String> values = new HashMap<>();
        values.put("server.port", "9090");
        values.put("server.host", "localhost");

        // Build the configuration, registering the mapping with an explicit prefix
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addConfigSource(new MapConfigSource("test-source", values, 100))
                .withMapping(Server.class, "server")
                .build();

        // Retrieve the mapping instance
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Mapping instance should not be null", server);

        // Verify that the values are correctly bound from the config source
        assertEquals("Port should be read from the config source", 9090, server.port());
        assertEquals("Host should be read from the config source", "localhost", server.host());
    }
}
