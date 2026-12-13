package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_53_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a builder with default settings
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered customizers
        assertTrue("Default should be true", builder.isAddDiscoveredCustomizers());

        // Explicitly enable discovered customizers (no‑arg method)
        builder.addDiscoveredCustomizers();

        // The flag should still be true after the explicit call
        assertTrue("After calling addDiscoveredCustomizers(), should still be true",
                builder.isAddDiscoveredCustomizers());
    }
}
