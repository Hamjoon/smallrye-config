package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_53_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – by default discovered customizers should be enabled
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Discovered customizers should be enabled by default",
                builder.isAddDiscoveredCustomizers());

        // The no‑arg addDiscoveredCustomizers() method only enables (it is a no‑op when already enabled)
        builder.addDiscoveredCustomizers();
        assertTrue("Discovered customizers should remain enabled after calling addDiscoveredCustomizers()",
                builder.isAddDiscoveredCustomizers());
    }
}
