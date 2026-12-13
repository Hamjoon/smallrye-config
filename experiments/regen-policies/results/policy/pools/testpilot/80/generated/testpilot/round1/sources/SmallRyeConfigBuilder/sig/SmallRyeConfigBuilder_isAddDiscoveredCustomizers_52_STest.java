package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredCustomizers_52_STest {

    @Test
    public void testIsAddDiscoveredCustomizers() {
        // Create a new builder – the default should be to add discovered customizers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("By default discovered customizers should be added", builder.isAddDiscoveredCustomizers());

        // Disable the addition of discovered customizers
        builder.addDiscoveredCustomizers(false);
        assertFalse("After disabling, discovered customizers should not be added", builder.isAddDiscoveredCustomizers());

        // Re‑enable and verify again
        builder.addDiscoveredCustomizers(true);
        assertTrue("After re‑enabling, discovered customizers should be added again", builder.isAddDiscoveredCustomizers());
    }
}
