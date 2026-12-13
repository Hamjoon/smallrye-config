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

        // The builder only provides a no‑arg method to enable the feature.
        // Invoking it should leave the flag true.
        builder.addDiscoveredValidator();
        assertTrue("addDiscoveredValidator should remain true after invoking the no‑arg method",
                builder.isAddDiscoveredValidator());

        // No API is available to explicitly disable the discovered validator in this version,
        // so the test only verifies that the flag stays true when the enabling method is called.
    }
}
