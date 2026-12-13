package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_58_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a fresh builder – the default should be to add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default SmallRyeConfigBuilder should add discovered sources",
                builder.isAddDiscoveredSources());

        // Disable the addition of discovered sources and verify the flag changes
        builder.addDiscoveredSources(false);
        assertFalse("After calling addDiscoveredSources(false) the flag must be false",
                builder.isAddDiscoveredSources());

        // Re‑enable the addition of discovered sources and verify again
        builder.addDiscoveredSources(true);
        assertTrue("After calling addDiscoveredSources(true) the flag must be true again",
                builder.isAddDiscoveredSources());
    }
}
