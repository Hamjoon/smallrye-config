package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_57_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a new builder – the default should be to add discovered secret key handlers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredSecretKeysHandlers() should be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the feature and verify the flag changes accordingly
        builder.addDiscoveredSecretKeysHandlers(false);
        assertFalse("After disabling, isAddDiscoveredSecretKeysHandlers() should be false",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable the feature and verify the flag is true again
        builder.addDiscoveredSecretKeysHandlers(true);
        assertTrue("After re‑enabling, isAddDiscoveredSecretKeysHandlers() should be true",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
