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

        // Disable discovered customizers and verify the flag changes accordingly
        builder.addDiscoveredCustomizers(false);
        assertFalse("Discovered customizers should be disabled after calling addDiscoveredCustomizers(false)",
                builder.isAddDiscoveredCustomizers());

        // Re‑enable discovered customizers and verify again
        builder.addDiscoveredCustomizers(true);
        assertTrue("Discovered customizers should be re‑enabled after calling addDiscoveredCustomizers(true)",
                builder.isAddDiscoveredCustomizers());
    }
}
