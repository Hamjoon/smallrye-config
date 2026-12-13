package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredValidator_6_STest {

    @Test
    public void testAddDiscoveredValidator() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredValidator();

        // The method should be fluent – it must return the same builder instance
        assertSame("addDiscoveredValidator should return the same builder instance", builder, returned);

        // Build the configuration – this should succeed even when no validators are discovered
        SmallRyeConfig config = builder.build();

        // Verify that a config instance is produced and is not null
        assertNotNull("Config should be built successfully", config);
    }
}
