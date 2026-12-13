package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredConverters_55_STest {

    @Test
    public void testIsAddDiscoveredConverters() {
        // Create a new builder and verify the default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default, discovered converters should be added", builder.isAddDiscoveredConverters());

        // Disable the addition of discovered converters and verify the change
        builder.addDiscoveredConverters(false);
        assertFalse("After disabling, discovered converters should not be added", builder.isAddDiscoveredConverters());

        // Re‑enable and verify again
        builder.addDiscoveredConverters(true);
        assertTrue("After re‑enabling, discovered converters should be added again", builder.isAddDiscoveredConverters());
    }
}
