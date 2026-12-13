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

        // When addDefaultSources is set to false, the default sources (system properties, env vars, etc.)
        // must not be present. The builder may still contain internal sources, so we only check that
        // none of the well‑known default sources are in the resulting configuration.
        SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false)
                .build();

        boolean hasSystemProperties = configWithoutDefaults.getConfigSources().stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("system"));
        boolean hasEnvVariables = configWithoutDefaults.getConfigSources().stream()
                .anyMatch(cs -> cs.getName().toLowerCase().contains("env"));

        assertFalse("System properties source should not be present when addDefaultSources is false", hasSystemProperties);
        assertFalse("Environment variables source should not be present when addDefaultSources is false", hasEnvVariables);
    }
}
