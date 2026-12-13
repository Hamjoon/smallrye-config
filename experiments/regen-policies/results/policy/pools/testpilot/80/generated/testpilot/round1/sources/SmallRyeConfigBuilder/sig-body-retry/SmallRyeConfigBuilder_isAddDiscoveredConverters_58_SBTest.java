package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_58_SBTest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // Create a builder with default settings
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered converters
        assertTrue("Default should add discovered converters", builder.isAddDiscoveredConverters());

        // The builder only provides a no‑arg method to enable discovered converters.
        // Calling it should leave the flag true (it is already true by default).
        builder.addDiscoveredConverters();
        assertTrue("After calling addDiscoveredConverters(), should still add discovered converters",
                builder.isAddDiscoveredConverters());

        // No API is currently provided to disable discovered converters, so we only verify
        // that the flag remains true after the explicit enable call.
    }
}
