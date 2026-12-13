package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_STest {

    @Test
    public void testAddDiscoveredConverters() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test and verify the fluent API contract
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();
        assertSame("addDiscoveredConverters should return the same builder instance", builder, returned);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that a known converter (e.g., Integer) is available after discovery.
        // The SmallRyeConfig API provides a getConverter method for this purpose.
        assertNotNull("Integer converter should be discovered and registered",
                config.getConverter(Integer.class));

        // Additionally, verify that a String converter (which is always present) is still available.
        assertNotNull("String converter should be present", config.getConverter(String.class));
    }
}
