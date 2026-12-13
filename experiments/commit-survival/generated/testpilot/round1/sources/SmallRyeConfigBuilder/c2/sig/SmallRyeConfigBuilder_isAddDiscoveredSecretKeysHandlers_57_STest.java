package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_57_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a fresh builder – it should have the default behaviour enabled
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default should be true", builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the feature and verify the flag changes accordingly
        builder.addDiscoveredSecretKeysHandlers(false);
        assertFalse("After disabling, flag should be false", builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable the feature and verify again
        builder.addDiscoveredSecretKeysHandlers(true);
        assertTrue("After re‑enabling, flag should be true", builder.isAddDiscoveredSecretKeysHandlers());
    }
}
