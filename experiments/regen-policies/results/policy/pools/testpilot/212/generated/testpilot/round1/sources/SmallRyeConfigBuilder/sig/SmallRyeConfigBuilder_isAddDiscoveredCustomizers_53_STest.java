package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_53_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a builder with default settings
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered customizers
        assertTrue("Default should be true", builder.isAddDiscoveredCustomizers());

        // Disable the addition of discovered customizers
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling, should be false", builder.isAddDiscoveredCustomizers());

        // Re‑enable the addition of discovered customizers
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling, should be true", builder.isAddDiscoveredCustomizers());
    }
}
