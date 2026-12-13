package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // By default the builder should add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredCustomizers());

        // The no‑arg method simply enables the feature (it is already enabled by default)
        SmallRyeConfigBuilder returned = builder.addDiscoveredCustomizers();
        assertSame("Fluent API should return the same builder instance", builder, returned);
        assertTrue("After calling the no‑arg method it should still be true", builder.isAddDiscoveredCustomizers());

        // No API is available to disable discovered customizers in this version,
        // so we only verify that the enabled state remains true.
    }
}
