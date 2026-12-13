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

        // Disable the feature and verify the flag changes accordingly
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling, should be false", builder.isAddDiscoveredCustomizers());

        // Re‑enable the feature and verify the flag is true again
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling, should be true", builder.isAddDiscoveredCustomizers());
    }
}
