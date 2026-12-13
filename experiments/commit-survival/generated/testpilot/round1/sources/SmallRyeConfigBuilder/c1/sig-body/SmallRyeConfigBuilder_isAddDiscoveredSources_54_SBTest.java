package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a new builder – by default SmallRyeConfigBuilder enables discovered sources.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default addDiscoveredSources should be true", builder.isAddDiscoveredSources());

        // Disable the discovery of sources and verify the flag changes accordingly.
        builder.addDiscoveredSources(false);
        assertFalse("After disabling, addDiscoveredSources should be false", builder.isAddDiscoveredSources());

        // Re‑enable the discovery of sources and verify the flag is true again.
        builder.addDiscoveredSources(true);
        assertTrue("After re‑enabling, addDiscoveredSources should be true", builder.isAddDiscoveredSources());
    }
}
