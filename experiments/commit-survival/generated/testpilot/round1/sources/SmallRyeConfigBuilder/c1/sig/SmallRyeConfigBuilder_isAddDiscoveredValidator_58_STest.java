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

        // Explicitly disable the feature and verify the getter reflects the change
        builder.addDiscoveredValidator(false);
        assertFalse("After disabling, should be false", builder.isAddDiscoveredValidator());

        // Re‑enable using the no‑arg overload (if present) and verify again
        builder.addDiscoveredValidator(); // sets it back to true
        assertTrue("After re‑enabling, should be true", builder.isAddDiscoveredValidator());
    }
}
