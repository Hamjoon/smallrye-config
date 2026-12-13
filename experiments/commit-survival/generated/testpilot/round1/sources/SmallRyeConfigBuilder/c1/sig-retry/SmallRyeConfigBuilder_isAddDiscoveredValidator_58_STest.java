package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredValidator_58_STest {

    @Test
    public void testIsAddDiscoveredValidator() {
        // By default the builder should add discovered validators
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredValidator());

        // The no‑arg overload only enables the feature (it is already enabled by default)
        builder.addDiscoveredValidator(); // should keep the flag true
        assertTrue("After calling the no‑arg overload, should still be true",
                builder.isAddDiscoveredValidator());
    }
}
