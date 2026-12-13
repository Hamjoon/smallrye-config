package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_57_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // By default the builder should add discovered secret‑key handlers
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of isAddDiscoveredSecretKeysHandlers() should be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the feature – the builder provides a 'with' method for this purpose
        builder.withDiscoveredSecretKeysHandlers(false);
        assertFalse("After disabling, isAddDiscoveredSecretKeysHandlers() should be false",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable the feature and verify the flag is true again
        builder.withDiscoveredSecretKeysHandlers(true);
        assertTrue("After re‑enabling, isAddDiscoveredSecretKeysHandlers() should be true",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
