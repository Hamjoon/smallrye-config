package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a new builder – by default the discovered sources should be added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered sources should be added by default", builder.isAddDiscoveredSources());

        // Disable the addition of discovered sources and verify the flag changes
        builder.addDiscoveredSources(false);
        assertFalse("Discovered sources should be disabled after calling addDiscoveredSources(false)",
                builder.isAddDiscoveredSources());

        // Re‑enable the addition of discovered sources and verify again
        builder.addDiscoveredSources(true);
        assertTrue("Discovered sources should be re‑enabled after calling addDiscoveredSources(true)",
                builder.isAddDiscoveredSources());
    }
}
