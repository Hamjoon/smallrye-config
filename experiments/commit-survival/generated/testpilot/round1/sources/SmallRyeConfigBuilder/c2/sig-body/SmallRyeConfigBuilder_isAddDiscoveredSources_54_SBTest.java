package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a new builder – by default the discovered sources flag should be true
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("addDiscoveredSources should be true by default", builder.isAddDiscoveredSources());

        // Disable the addition of discovered sources
        builder.addDiscoveredSources(false);
        assertFalse("addDiscoveredSources should be false after disabling", builder.isAddDiscoveredSources());

        // Re‑enable it and verify again
        builder.addDiscoveredSources(true);
        assertTrue("addDiscoveredSources should be true after re‑enabling", builder.isAddDiscoveredSources());
    }
}
