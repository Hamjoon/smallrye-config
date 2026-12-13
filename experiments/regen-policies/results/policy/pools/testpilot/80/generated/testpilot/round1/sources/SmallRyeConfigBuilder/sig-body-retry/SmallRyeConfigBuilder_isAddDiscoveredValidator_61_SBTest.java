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

        // The builder only provides a no‑arg method to enable discovered validators.
        // Invoking it should leave the flag true.
        builder.addDiscoveredValidator();
        assertTrue("addDiscoveredValidator should remain true after invoking the no‑arg method",
                builder.isAddDiscoveredValidator());
    }
}
