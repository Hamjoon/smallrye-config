package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddSystemSources_64_STest {

    @Test
    public void testSetAddSystemSources() {
        // -----------------------------------------------------------------
        // When addSystemSources is false, the builder must not add the
        // standard "System Properties" and "Environment Variables" sources.
        // -----------------------------------------------------------------
        SmallRyeConfig configWithoutSystem = new SmallRyeConfigBuilder()
                .setAddSystemSources(false)
                .build();

        boolean foundSystemProps = false;
        boolean foundEnvVars = false;
        for (ConfigSource source : configWithoutSystem.getConfigSources()) {
            if (isSystemPropertiesSource(source)) {
                foundSystemProps = true;
            }
            if (isEnvironmentVariablesSource(source)) {
                foundEnvVars = true;
            }
        }

        assertFalse("System Properties source should NOT be present when addSystemSources is false",
                foundSystemProps);
        assertFalse("Environment Variables source should NOT be present when addSystemSources is false",
                foundEnvVars);

        // -----------------------------------------------------------------
        // When addSystemSources is true (the default), the builder must add
        // both standard sources.
        // -----------------------------------------------------------------
        SmallRyeConfig configWithSystem = new SmallRyeConfigBuilder()
                .setAddSystemSources(true)
                .build();

        foundSystemProps = false;
        foundEnvVars = false;
        for (ConfigSource source : configWithSystem.getConfigSources()) {
            if (isSystemPropertiesSource(source)) {
                foundSystemProps = true;
            }
            if (isEnvironmentVariablesSource(source)) {
                foundEnvVars = true;
            }
        }

        assertTrue("System Properties source should be present when addSystemSources is true",
                foundSystemProps);
        assertTrue("Environment Variables source should be present when addSystemSources is true",
                foundEnvVars);
    }

    /**
     * Detects the System Properties config source. SmallRye uses a class name that
     * contains "SystemProperties" (e.g., {@code SystemPropertiesConfigSource}).
     */
    private boolean isSystemPropertiesSource(ConfigSource source) {
        String className = source.getClass().getSimpleName();
        return className.toLowerCase().contains("systemproperties")
                || source.getName().toLowerCase().contains("system properties");
    }

    /**
     * Detects the Environment Variables config source. SmallRye uses a class name that
     * contains "Env" or "EnvironmentVariables" (e.g., {@code EnvConfigSource}).
     */
    private boolean isEnvironmentVariablesSource(ConfigSource source) {
        String className = source.getClass().getSimpleName();
        return className.toLowerCase().contains("env")
                || source.getName().toLowerCase().contains("environment variables");
    }
}
