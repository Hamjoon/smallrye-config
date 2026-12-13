package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_62_SBTest {

    @Test
    public void testSetAddDefaultSources() {
        // By default the builder adds the default config sources (system properties, env vars, etc.)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder().build();
        assertTrue("Default config sources should be present when addDefaultSources is true (default)",
                configWithDefaults.getConfigSources().iterator().hasNext());

        // When addDefaultSources is set to false, no default sources should be present
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();
        assertFalse("No config sources should be present when addDefaultSources is false",
                configWithoutDefaults.getConfigSources().iterator().hasNext());
    }
}
