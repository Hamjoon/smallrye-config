package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredValidator_6_STest {

    @Test
    public void testAddDiscoveredValidator() {
        // Create a fresh builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredValidator should return the same builder instance", builder, returned);

        // Build the configuration to ensure that the builder remains usable after the call.
        // No exception should be thrown even if no validators were discovered.
        SmallRyeConfig config = builder.build();

        // The resulting config must be non‑null
        assertNotNull("Config built after addDiscoveredValidator must not be null", config);
    }
}
