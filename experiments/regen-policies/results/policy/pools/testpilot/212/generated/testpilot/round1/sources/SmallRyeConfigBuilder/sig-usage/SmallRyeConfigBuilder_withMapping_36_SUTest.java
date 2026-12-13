package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.inject.WithDefault;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withMapping_36_SUTest {

    // -----------------------------------------------------------------------
    // Mapping interface used for the test
    // -----------------------------------------------------------------------
    @ConfigMappings(prefix = "server")
    public interface ServerConfig extends ConfigMappings.ConfigClass {
        @WithDefault("8080")
        int port();
    }

    @Test
    public void testWithMapping() {
        // Build a SmallRyeConfig that knows about the ServerConfig mapping
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .withMapping(ServerConfig.class)   // <-- method under test
                .addDefaultSources()               // ensure there is at least one source
                .build();

        // 1. The mapping should be usable via the regular Config API
        int portViaConfig = config.getValue("server.port", Integer.class);
        assertEquals("The default value defined in the mapping should be visible", 8080, portViaConfig);

        // 2. The mapping should also be accessible through the mapping API
        ServerConfig mapping = config.getConfigMapping(ServerConfig.class);
        assertNotNull("Mapping instance must be non‑null", mapping);
        assertEquals("Mapping method should return the same default value", 8080, mapping.port());
    }
}
