package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_62_STest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // Create a new builder – the default should be to add discovered validators
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredValidator() should be true",
                builder.isAddDiscoveredValidator());

        // The builder only provides a no‑arg method to enable discovered validators.
        // Calling it should leave the flag true.
        builder.addDiscoveredValidator();
        assertTrue("After calling addDiscoveredValidator() the flag should still be true",
                builder.isAddDiscoveredValidator());

        // Currently there is no API to disable discovered validators, so the flag remains true.
        // This test documents the existing behaviour.
    }
}
