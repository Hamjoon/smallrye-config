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
            String name = source.getName();
            if ("System Properties".equalsIgnoreCase(name)) {
                foundSystemProps = true;
            }
            if ("Environment Variables".equalsIgnoreCase(name)) {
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
            String name = source.getName();
            if ("System Properties".equalsIgnoreCase(name)) {
                foundSystemProps = true;
            }
            if ("Environment Variables".equalsIgnoreCase(name)) {
                foundEnvVars = true;
            }
        }

        assertTrue("System Properties source should be present when addSystemSources is true",
                foundSystemProps);
        assertTrue("Environment Variables source should be present when addSystemSources is true",
                foundEnvVars);
    }
}
