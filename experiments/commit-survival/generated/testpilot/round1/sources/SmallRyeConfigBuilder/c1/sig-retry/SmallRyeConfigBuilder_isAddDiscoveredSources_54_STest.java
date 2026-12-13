package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_54_STest {

    @Test
    public void testIsAddDiscoveredSources() {
        // By default, discovered sources are added
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered sources should be added by default", builder.isAddDiscoveredSources());

        // The builder provides a no‑arg method to enable discovered sources.
        // Invoking it should leave the flag true (it is already true by default).
        builder.addDiscoveredSources();
        assertTrue("Discovered sources should still be enabled after calling addDiscoveredSources()", 
                   builder.isAddDiscoveredSources());
    }
}
