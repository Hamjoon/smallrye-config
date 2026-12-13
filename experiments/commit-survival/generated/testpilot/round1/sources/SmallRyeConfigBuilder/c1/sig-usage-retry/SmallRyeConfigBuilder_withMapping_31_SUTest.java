package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.HashMap;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_31_SUTest {

    /**
     * Simple {@link ConfigSource} implementation backed by a {@link Map}.
     */
    private static class SimpleMapConfigSource implements ConfigSource {
        private final String name;
        private final int ordinal;
        private final Map<String, String> properties;

        SimpleMapConfigSource(String name, Map<String, String> properties, int ordinal) {
            this.name = name;
            this.ordinal = ordinal;
            // Defensive copy to avoid external mutation
            this.properties = new HashMap<>(properties);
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
            return properties.keySet();
        }
    }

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
        ConfigSource mapSource = new SimpleMapConfigSource("test-map", props, 100);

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
        ConfigSource partialSource = new SimpleMapConfigSource("partial-map", partialProps, 100);
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .withSources(partialSource)
                .withMapping(Server.class)
                .build();

        Server serverWithDefaults = configWithDefaults.getConfigMapping(Server.class);
        assertNotNull("Mapping instance with defaults must not be null", serverWithDefaults);
        assertEquals("Port should be read from the partial source", 7070, serverWithDefaults.port());
        // host is missing → default value defined in the interface should be used
        assertEquals("Default host should be used when missing", "localhost", serverWithDefaults.host());
    }
}
