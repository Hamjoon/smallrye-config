package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_61_STest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // Create a new builder and verify the default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        boolean defaultValue = builder.isAddDiscoveredValidator();
        // The default is expected to be true (as per SmallRye Config's design)
        assertTrue("Default addDiscoveredValidator should be true", defaultValue);

        // Disable the discovered validator feature
        builder.addDiscoveredValidator(false);
        assertFalse("addDiscoveredValidator should be false after disabling", builder.isAddDiscoveredValidator());

        // Re‑enable the discovered validator feature
        builder.addDiscoveredValidator(true);
        assertTrue("addDiscoveredValidator should be true after re‑enabling", builder.isAddDiscoveredValidator());
    }
}
