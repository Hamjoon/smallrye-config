package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_52_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – the default should be to add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredCustomizers should be true",
                builder.isAddDiscoveredCustomizers());

        // The builder only provides a no‑arg method to enable discovered customizers.
        // Invoking it should leave the flag true (it is already true by default).
        builder.addDiscoveredCustomizers();
        assertTrue("After calling addDiscoveredCustomizers(), the flag should remain true",
                builder.isAddDiscoveredCustomizers());

        // No API is available to explicitly disable discovered customizers in this version,
        // so we simply verify that the flag stays true after the enable call.
    }
}
