package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_STest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();

        // Verify that the method returns the same builder (fluent API)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Build the configuration to ensure that the builder is still functional after the call
        SmallRyeConfig config = builder.build();

        // Basic sanity checks on the produced config
        assertNotNull("Config should not be null after building", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);
    }
}
