package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.Config;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_getMappingsBuilder_51_STest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetMappingsBuilder() {
        // Create a new builder
        SmallRyeConfigBuilder configBuilder = new SmallRyeConfigBuilder();

        // Register a mapping directly on the builder (the current API does not expose a
        // separate mappings builder, so we use the public withMapping method).
        configBuilder.withMapping(MyConfig.class);

        // Build the Config instance
        Config config = configBuilder.build();
        assertNotNull("Config should not be null", config);

        // Retrieve the mapping instance from the built Config – it must be present.
        MyConfig myConfig = config.getConfigMapping(MyConfig.class);
        assertNotNull("Mapping instance should be available", myConfig);
    }
}
