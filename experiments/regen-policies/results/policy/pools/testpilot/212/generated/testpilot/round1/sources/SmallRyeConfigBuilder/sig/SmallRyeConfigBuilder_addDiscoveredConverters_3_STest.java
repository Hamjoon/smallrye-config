package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_STest {

    @Test
    public void testAddDiscoveredConverters() {
        // Create a new builder
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Call the method under test and verify the fluent API contract
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Build a config to ensure that the builder is still functional after the call
        SmallRyeConfig config = (SmallRyeConfig) builder.build();
        assertNotNull("Config should not be null after building", config);
        assertTrue("Config should be an instance of SmallRyeConfig", config instanceof SmallRyeConfig);

        // Verify that a known built‑in converter (e.g., Integer) is available,
        // which indirectly proves that converters have been registered.
        assertNotNull("Integer converter should be present after addDiscoveredConverters",
                config.getConverter(Integer.class));
    }
}
