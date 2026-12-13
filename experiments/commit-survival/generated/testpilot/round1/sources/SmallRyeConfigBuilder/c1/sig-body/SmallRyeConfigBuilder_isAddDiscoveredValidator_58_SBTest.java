package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_SBTest {

    @Test
    public void testIsAddDiscoveredValidator() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Verify the default value (the library defines it as true)
        assertTrue("Default addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());

        // Disable the discovered validator and verify
        builder.addDiscoveredValidator(false);
        assertFalse("After disabling, addDiscoveredValidator should be false", builder.isAddDiscoveredValidator());

        // Re‑enable the discovered validator and verify
        builder.addDiscoveredValidator(true);
        assertTrue("After re‑enabling, addDiscoveredValidator should be true", builder.isAddDiscoveredValidator());
    }
}
