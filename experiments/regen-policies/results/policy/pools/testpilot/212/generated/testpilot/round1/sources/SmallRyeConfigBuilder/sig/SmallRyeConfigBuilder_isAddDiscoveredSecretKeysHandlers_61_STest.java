package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_61_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a new builder and verify the default value
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the discovered secret‑keys handlers and verify the flag changes
        builder.addDiscoveredSecretKeysHandlers(false);
        assertFalse("After disabling, flag should be false", builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable and verify again
        builder.addDiscoveredSecretKeysHandlers(true);
        assertTrue("After re‑enabling, flag should be true", builder.isAddDiscoveredSecretKeysHandlers());
    }
}
