package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.MapConfigSource;
import org.eclipse.microprofile.config.inject.ConfigProperty;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.eclipse.microprofile.config.Config;
import org.eclipse.microprofile.config.ConfigProvider;
import org.eclipse.microprofile.config.ConfigMapping;
import org.eclipse.microprofile.config.WithDefault;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SUTest {

    @ConfigMapping(prefix = "server")
    public interface Server {
        @WithDefault("8080")
        int port();

        @WithDefault("localhost")
        String host();
    }

    @Test
    public void testWithMapping() {
        // Prepare a simple map‑based config source
        Map<String, String> props = Map.of(
                "server.port", "9090",
                "server.host", "example.com"
        );
        ConfigSource mapSource = new MapConfigSource("test-map", props, 100);

        // Build the configuration, registering the mapping class
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withSources(mapSource)
                .withMapping(Server.class)
                .build();

        // Retrieve the mapping instance
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Mapping instance must not be null", server);
        assertEquals("Port should be read from the map source", 9090, server.port());
        assertEquals("Host should be read from the map source", "example.com", server.host());

        // Verify that default values are honoured when a property is missing
        Map<String, String> partialProps = Collections.singletonMap("server.port", "7070");
        ConfigSource partialSource = new MapConfigSource("partial-map", partialProps, 100);
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .withSources(partialSource)
                .withMapping(Server.class)
                .build();

        Server serverWithDefaults = configWithDefaults.getConfigMapping(Server.class);
        assertNotNull(serverWithDefaults);
        assertEquals(7070, serverWithDefaults.port());
        // host is missing → default value defined in the interface should be used
        assertEquals("localhost", serverWithDefaults.host());
    }
}
