package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_62_STest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // Create a new builder – the default should be to add discovered validators
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredValidator() should be true", builder.isAddDiscoveredValidator());

        // Disable the addition of discovered validators and verify the flag changes
        builder.addDiscoveredValidator(false);
        assertFalse("After calling addDiscoveredValidator(false) the flag should be false",
                builder.isAddDiscoveredValidator());

        // Re‑enable it and verify again
        builder.addDiscoveredValidator(true);
        assertTrue("After calling addDiscoveredValidator(true) the flag should be true again",
                builder.isAddDiscoveredValidator());
    }
}
