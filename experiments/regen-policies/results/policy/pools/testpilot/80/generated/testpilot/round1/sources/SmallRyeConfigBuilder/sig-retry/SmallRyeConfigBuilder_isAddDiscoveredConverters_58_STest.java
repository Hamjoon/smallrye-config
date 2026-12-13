package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_58_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // By default the builder should add discovered converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredConverters());

        // The builder provides a no‑arg method to enable discovered converters.
        // Invoking it should keep the flag true.
        builder.addDiscoveredConverters();
        assertTrue("After invoking addDiscoveredConverters(), should still be true",
                builder.isAddDiscoveredConverters());

        // The current SmallRyeConfigBuilder API does not expose a method to
        // disable discovered converters, so we only verify that the flag
        // remains true after the explicit enable call.
    }
}
