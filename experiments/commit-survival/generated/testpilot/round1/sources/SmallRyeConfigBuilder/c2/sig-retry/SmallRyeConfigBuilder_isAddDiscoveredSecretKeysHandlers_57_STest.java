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

        // The builder provides a no‑arg method to enable the handler.
        // Invoking it should keep the flag true.
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue("After invoking addDiscoveredSecretKeysHandlers(), flag should remain true",
                builder.isAddDiscoveredSecretKeysHandlers());

        // The current SmallRyeConfigBuilder API does not expose a method to
        // explicitly disable the discovered secret‑keys handlers, so we only
        // verify that the flag stays true after the enable call.
    }
}
