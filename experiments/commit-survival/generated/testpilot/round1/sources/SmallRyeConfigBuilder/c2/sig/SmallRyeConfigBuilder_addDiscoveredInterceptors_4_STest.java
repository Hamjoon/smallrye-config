package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredInterceptors_4_STest {

    @Test
    public void testAddDiscoveredInterceptors() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder result = builder.addDiscoveredInterceptors();

        // Verify that the method returns the same builder instance (fluent API)
        assertSame("addDiscoveredInterceptors should return the same builder instance", builder, result);
    }
}
