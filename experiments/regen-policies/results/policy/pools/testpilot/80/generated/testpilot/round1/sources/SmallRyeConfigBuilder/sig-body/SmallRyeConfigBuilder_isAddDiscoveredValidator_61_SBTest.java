package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_61_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // Create a new builder – the default for addDiscoveredValidator should be true
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());

        // Disable the discovered validator and verify the flag changes
        builder.addDiscoveredValidator(false);
        assertFalse("addDiscoveredValidator should be false after disabling", builder.isAddDiscoveredValidator());

        // Re‑enable the discovered validator and verify again
        builder.addDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after re‑enabling", builder.isAddDiscoveredValidator());
    }
}
