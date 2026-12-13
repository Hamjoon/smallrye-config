package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_STest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // Create a fresh builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test and verify it returns the same builder (fluent API contract)
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, returned);

        // Build a config to ensure that the builder remains functional after the call
        SmallRyeConfig config = builder.build();
        assertNotNull("Config built after addDiscoveredCustomizers must not be null", config);

        // The resulting config should contain at least one config source (the default sources)
        assertFalse("Config should have at least one ConfigSource", config.getConfigSources().isEmpty());
    }
}
