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

        // Explicitly enable discovered sources using the no‑arg method.
        builder.addDiscoveredSources();
        assertTrue("After calling addDiscoveredSources(), the flag should still be true",
                builder.isAddDiscoveredSources());
    }
}
