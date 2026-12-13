package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_60_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Explicitly disable the discovered secret‑keys handlers and verify the flag changes.
        builder.addDiscoveredSecretKeysHandlers(false);
        assertFalse("The builder should report that discovered secret‑keys handlers are not added after disabling.",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Re‑enable the discovered secret‑keys handlers and verify the flag changes back.
        builder.addDiscoveredSecretKeysHandlers(true);
        assertTrue("The builder should report that discovered secret‑keys handlers are added after enabling.",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
