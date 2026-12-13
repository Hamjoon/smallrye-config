package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_61_SBTest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        // By default the flag should be true (the library's default)
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        assertTrue("Default value of addDiscoveredSecretKeysHandlers should be true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // The builder provides a no‑arg method that enables the handlers.
        // Invoking it should leave the flag true (idempotent operation).
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue("After invoking addDiscoveredSecretKeysHandlers(), the flag should remain true",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
