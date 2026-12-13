package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a fresh builder – the default should be to add discovered customizers.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredCustomizers() should be true",
                builder.isAddDiscoveredCustomizers());

        // The current API only provides a no‑arg method to enable discovery.
        // Invoking it should leave the flag true (it is already true by default).
        builder.addDiscoveredCustomizers();
        assertTrue("After calling addDiscoveredCustomizers(), isAddDiscoveredCustomizers() should remain true",
                builder.isAddDiscoveredCustomizers());

        // No API exists to explicitly disable discovery, so we only verify that the
        // flag stays true after the enable call.
    }
}
