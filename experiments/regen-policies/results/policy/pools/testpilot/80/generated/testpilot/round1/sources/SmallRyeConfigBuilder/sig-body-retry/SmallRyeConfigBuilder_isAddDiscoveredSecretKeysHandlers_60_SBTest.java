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

        // The public API only provides a method to enable the feature.
        // Invoking it should leave the flag true.
        builder.addDiscoveredSecretKeysHandlers();

        // Verify that the flag is still true
        assertTrue("After invoking addDiscoveredSecretKeysHandlers(), the flag should remain true",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
