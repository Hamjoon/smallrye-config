package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredCustomizers_1_STest {

    @Test
    public void testAddDiscoveredCustomizers() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder result = builder.addDiscoveredCustomizers();

        // Verify that the method returns the same builder instance (fluent API contract)
        assertSame("addDiscoveredCustomizers should return the same builder instance", builder, result);
    }
}
