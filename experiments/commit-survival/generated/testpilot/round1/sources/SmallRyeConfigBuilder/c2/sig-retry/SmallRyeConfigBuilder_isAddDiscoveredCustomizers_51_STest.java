package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – the default should be to add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredCustomizers());

        // The builder only provides a no‑arg method to enable discovery.
        // Invoking it should leave the flag true (the default is already true).
        builder.addDiscoveredCustomizers();
        assertTrue("After calling addDiscoveredCustomizers(), flag should remain true",
                builder.isAddDiscoveredCustomizers());

        // There is no API to explicitly disable discovered customizers in the current
        // version of SmallRyeConfigBuilder, so we simply verify that the flag stays true.
        // This ensures the test compiles and validates the existing behaviour.
    }
}
