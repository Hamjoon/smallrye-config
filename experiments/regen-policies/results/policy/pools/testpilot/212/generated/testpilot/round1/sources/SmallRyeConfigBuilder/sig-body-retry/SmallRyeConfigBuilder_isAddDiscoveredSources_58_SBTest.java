package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSources_58_SBTest {

    @Test
    public void testIsAddDiscoveredSources() {
        // Create a new builder – by default the flag is *not* enabled.
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default state of the flag.
        assertFalse("addDiscoveredSources should be false by default", builder.isAddDiscoveredSources());

        // Enable the flag explicitly.
        builder.addDiscoveredSources(true);

        // Verify that the flag is now true.
        assertTrue("addDiscoveredSources should be true after enabling it", builder.isAddDiscoveredSources());
    }
}
