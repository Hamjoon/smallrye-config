package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default the builder should add discovered sources
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered sources should be added by default", builder.isAddDiscoveredSources());

        // The builder only provides a no‑arg addDiscoveredSources() method which
        // enables the feature (it is already enabled by default). Invoking it
        // should leave the flag true.
        builder.addDiscoveredSources();
        assertTrue("Discovered sources should still be enabled after calling addDiscoveredSources()", 
                   builder.isAddDiscoveredSources());
    }
}
