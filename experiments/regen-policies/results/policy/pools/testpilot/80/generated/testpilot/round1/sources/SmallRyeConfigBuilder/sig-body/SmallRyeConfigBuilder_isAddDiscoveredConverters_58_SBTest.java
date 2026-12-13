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

        // Disable the addition of discovered converters
        builder.addDiscoveredConverters(false);
        assertFalse("After disabling, should not add discovered converters", builder.isAddDiscoveredConverters());

        // Re‑enable and verify again
        builder.addDiscoveredConverters(true);
        assertTrue("After re‑enabling, should add discovered converters again", builder.isAddDiscoveredConverters());
    }
}
