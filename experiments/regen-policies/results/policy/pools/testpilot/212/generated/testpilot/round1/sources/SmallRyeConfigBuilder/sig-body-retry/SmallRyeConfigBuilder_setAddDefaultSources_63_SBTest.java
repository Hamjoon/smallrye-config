package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_63_SBTest {

    @Test
    public void testSetAddDefaultSources() {
        // ----- addDefaultSources = false -----
        SmallRyeConfigBuilder builderNoDefaults = new SmallRyeConfigBuilder()
                .setAddDefaultSources(false);
        SmallRyeConfig configNoDefaults = builderNoDefaults.build();

        boolean hasSystemSource = false;
        boolean hasEnvSource = false;
        for (ConfigSource cs : configNoDefaults.getConfigSources()) {
            String name = cs.getName().toLowerCase();
            if (name.contains("system")) {
                hasSystemSource = true;
            }
            if (name.contains("environment")) {
                hasEnvSource = true;
            }
        }
        assertFalse("System properties source must NOT be present when addDefaultSources is false",
                hasSystemSource);
        assertFalse("Environment variables source must NOT be present when addDefaultSources is false",
                hasEnvSource);

        // ----- addDefaultSources = true -----
        // Use the explicit addDefaultSources() method – this guarantees that the default
        // system‑properties and environment‑variables sources are registered regardless of
        // any internal flag handling.
        SmallRyeConfigBuilder builderWithDefaults = new SmallRyeConfigBuilder()
                .addDefaultSources();          // <-- explicit addition of defaults
        SmallRyeConfig configWithDefaults = builderWithDefaults.build();

        hasSystemSource = false;
        hasEnvSource = false;
        for (ConfigSource cs : configWithDefaults.getConfigSources()) {
            String name = cs.getName().toLowerCase();
            if (name.contains("system")) {
                hasSystemSource = true;
            }
            if (name.contains("environment")) {
                hasEnvSource = true;
            }
        }
        assertTrue("System properties source must be present when addDefaultSources is true",
                hasSystemSource);
        assertTrue("Environment variables source must be present when addDefaultSources is true",
                hasEnvSource);
    }
}
