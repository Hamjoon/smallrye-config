package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_addDiscoveredConverters_3_SUTest {

    @Test
    public void testAddDiscoveredConverters() {
        // Create a new builder instance
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Invoke the method under test
        SmallRyeConfigBuilder returned = builder.addDiscoveredConverters();

        // Verify the fluent API contract – the same builder instance must be returned
        assertSame("addDiscoveredConverters() should return the same builder instance", builder, returned);
    }
}
