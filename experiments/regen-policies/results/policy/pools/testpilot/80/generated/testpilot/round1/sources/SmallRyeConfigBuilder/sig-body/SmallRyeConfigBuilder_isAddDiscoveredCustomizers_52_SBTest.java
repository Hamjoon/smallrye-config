package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_52_SBTest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – the default should be to add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredCustomizers should be true",
                builder.isAddDiscoveredCustomizers());

        // Disable the discovered customizers and verify the flag changes accordingly
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling, addDiscoveredCustomizers should be false",
                builder.isAddDiscoveredCustomizers());

        // Re‑enable and verify again
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling, addDiscoveredCustomizers should be true",
                builder.isAddDiscoveredCustomizers());
    }
}
