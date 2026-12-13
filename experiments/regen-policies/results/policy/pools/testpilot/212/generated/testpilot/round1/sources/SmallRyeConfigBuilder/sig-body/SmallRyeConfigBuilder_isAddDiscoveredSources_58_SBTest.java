package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_58_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a new builder – by default it should add discovered sources.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default state of the flag.
        assertTrue("addDiscoveredSources should be true by default", builder.isAddDiscoveredSources());
    }
}
