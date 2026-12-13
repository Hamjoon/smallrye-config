package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_51_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a fresh builder – the default should be to add discovered customizers.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredCustomizers() should be true", builder.isAddDiscoveredCustomizers());

        // Disable the discovery of customizers and verify the flag changes accordingly.
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling, isAddDiscoveredCustomizers() should be false", builder.isAddDiscoveredCustomizers());

        // Re‑enable the discovery and verify the flag is true again.
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling, isAddDiscoveredCustomizers() should be true", builder.isAddDiscoveredCustomizers());
    }
}
