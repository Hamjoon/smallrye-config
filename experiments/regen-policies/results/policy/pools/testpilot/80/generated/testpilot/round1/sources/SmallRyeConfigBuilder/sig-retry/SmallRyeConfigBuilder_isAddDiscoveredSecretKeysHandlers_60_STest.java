package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_isAddDiscoveredSecretKeysHandlers_60_STest {

    @Test
    public void testIsAddDiscoveredSecretKeysHandlers() {
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // By default the discovered secret‑keys handlers are not added.
        assertFalse("The builder should report that discovered secret‑keys handlers are not added by default.",
                builder.isAddDiscoveredSecretKeysHandlers());

        // Enable the discovered secret‑keys handlers and verify the flag changes.
        builder.addDiscoveredSecretKeysHandlers();
        assertTrue("The builder should report that discovered secret‑keys handlers are added after enabling.",
                builder.isAddDiscoveredSecretKeysHandlers());
    }
}
