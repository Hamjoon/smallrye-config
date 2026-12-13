package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_60_SBTest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a builder with default settings
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the builder should add discovered secret‑keys handlers
        assertTrue("Default value of addDiscoveredSecretKeysHandlers should be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the feature via the public API (if such a method exists)
        // The SmallRyeConfigBuilder API provides a fluent setter for this flag.
        builder.addDiscoveredSecretKeysHandlers(false);

        // Verify that the flag has been updated accordingly
        assertFalse("After disabling, addDiscoveredSecretKeysHandlers should be false",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
