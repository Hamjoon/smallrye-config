package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_59_SBTest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // By default the builder should add discovered converters
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredConverters());

        // The no‑arg addDiscoveredConverters() method enables the feature (it is already true)
        builder.addDiscoveredConverters();
        assertTrue("After calling addDiscoveredConverters(), flag should still be true",
                builder.isAddDiscoveredConverters());

        // In this version of SmallRyeConfigBuilder there is no method to disable
        // discovered converters, so we only verify that the flag stays true.
    }
}
