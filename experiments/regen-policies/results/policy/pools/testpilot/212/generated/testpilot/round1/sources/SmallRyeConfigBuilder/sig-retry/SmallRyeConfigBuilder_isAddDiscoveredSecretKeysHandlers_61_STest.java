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

        // The builder only provides a no‑arg method to add the handlers.
        // Invoking it should keep the flag true (the default behaviour).
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue("After invoking addDiscoveredSecretKeysHandlers(), flag should remain true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // No API exists to disable the flag directly; the test therefore confirms
        // that the flag stays true after the allowed operation.
    }
}
