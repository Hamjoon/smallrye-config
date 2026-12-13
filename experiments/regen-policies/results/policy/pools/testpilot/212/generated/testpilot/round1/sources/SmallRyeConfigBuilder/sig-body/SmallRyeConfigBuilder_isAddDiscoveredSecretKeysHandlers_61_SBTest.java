package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_61_SBTest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // Create a new builder – by default the flag should be true (the library's default)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredSecretKeysHandlers should be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Disable the discovered secret‑keys handlers via the builder API
        builder.addDiscoveredSecretKeysHandlers(false);
        assertFalse("After disabling, addDiscoveredSecretKeysHandlers should be false",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable it and verify the getter reflects the change
        builder.addDiscoveredSecretKeysHandlers(true);
        assertTrue("After re‑enabling, addDiscoveredSecretKeysHandlers should be true again",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
