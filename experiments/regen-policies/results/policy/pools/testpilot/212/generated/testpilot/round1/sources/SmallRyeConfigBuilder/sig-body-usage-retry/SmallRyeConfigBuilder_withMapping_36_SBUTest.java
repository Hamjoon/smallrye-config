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

public class SmallRyeConfigBuilder_withMapping_36_SBUTest {

    // ----------------------------------------------------------------------
    // Test configuration mapping interface
    // ----------------------------------------------------------------------
    @ConfigMapping(prefix = "server")
    public interface Server {
        int port();
    }

    // ----------------------------------------------------------------------
    // Simple ConfigSource that provides a single property
    // ----------------------------------------------------------------------
    private static class TestConfigSource implements ConfigSource {
        private final Map<String, String> props;

        TestConfigSource() {
            Map<String, String> map = new HashMap<>();
            map.put("server.port", "9090");
            this.props = Collections.unmodifiableMap(map);
        }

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
            return "test-config-source";
        }

        @Override
        public int getOrdinal() {
            // High enough to win over default sources
            return 500;
        }

        @Override
        public Set<String> getPropertyNames() {
            return props.keySet();
        }
    }

    @Test
    public void testWithMapping() {
        // Create a builder and verify the fluent API returns the same instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertSame("withMapping should return the builder itself", builder, builder.withMapping(Server.class));

        // Build a config that contains the test source and the mapping
        SmallRyeConfig config = builder
                .withSources(new TestConfigSource())
                .withMapping(Server.class) // register the mapping
                .build();

        // Retrieve the mapping and verify the value is correctly bound
        Server server = config.getConfigMapping(Server.class);
        assertNotNull("Config mapping should be available", server);
        assertEquals("Mapped property should be read from the custom source", 9090, server.port());
    }
}
