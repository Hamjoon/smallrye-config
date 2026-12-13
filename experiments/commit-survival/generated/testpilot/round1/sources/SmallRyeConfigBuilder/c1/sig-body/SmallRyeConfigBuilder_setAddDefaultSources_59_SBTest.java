package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_59_SBTest {

    @Test
    public void testSetAddDefaultSources() {
        // Build a config with the default sources enabled (the default behaviour)
        SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(true)
                .build();

        boolean hasSystemPropertiesSource = configWithDefaults.getConfigSources()
                .stream()
                .anyMatch(cs -> "System Properties".equals(cs.getName()));

        assertTrue("System Properties source must be present when addDefaultSources is true",
                hasSystemPropertiesSource);

        // Build a config with the default sources explicitly disabled
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();

        boolean hasSystemPropertiesSourceWhenDisabled = configWithoutDefaults.getConfigSources()
                .stream()
                .anyMatch(cs -> "System Properties".equals(cs.getName()));

        assertFalse("System Properties source must NOT be present when addDefaultSources is false",
                hasSystemPropertiesSourceWhenDisabled);
    }
}
