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

        // Disable the addition of discovered converters and verify the flag changes
        builder.addDiscoveredConverters(false);
        assertFalse("After disabling, should be false", builder.isAddDiscoveredConverters());

        // Re‑enable and verify again
        builder.addDiscoveredConverters(true);
        assertTrue("After re‑enabling, should be true", builder.isAddDiscoveredConverters());
    }
}
