package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // Create a new builder – the default should be to add discovered converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredConverters());

        // The current API only provides a no‑arg method to enable discovered converters.
        // Invoking it should leave the flag as true.
        builder.addDiscoveredConverters();
        assertTrue("After invoking addDiscoveredConverters(), flag should remain true",
                builder.isAddDiscoveredConverters());

        // No API exists to disable discovered converters in this version,
        // so the test only verifies the default and the effect of the available method.
    }
}
