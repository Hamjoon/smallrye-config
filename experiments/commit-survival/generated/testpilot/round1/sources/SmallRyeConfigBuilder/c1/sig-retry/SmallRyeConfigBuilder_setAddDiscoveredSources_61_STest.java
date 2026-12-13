package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDiscoveredSources_61_STest {

    @Test
    public void testSetAddDiscoveredSources() {
        // 1. Default builder – discovered sources (system properties, env vars) are added
        SmallRyeConfigBuilder defaultBuilder = new SmallRyeConfigBuilder();
        SmallRyeConfig defaultConfig = defaultBuilder.build();

        boolean hasSystemPropsDefault = false;
        boolean hasEnvVarsDefault = false;
        for (ConfigSource cs : defaultConfig.getConfigSources()) {
            // The concrete classes are more reliable than the name strings
            if (cs.getClass().getName().equals("io.smallrye.config.SystemPropertiesConfigSource")) {
                hasSystemPropsDefault = true;
            }
            if (cs.getClass().getName().equals("io.smallrye.config.EnvironmentVariablesConfigSource")) {
                hasEnvVarsDefault = true;
            }
        }
        assertTrue("Default config should contain the System properties source", hasSystemPropsDefault);
        assertTrue("Default config should contain the Environment variables source", hasEnvVarsDefault);

        // 2. Builder with discovered sources disabled – those sources must not be present
        SmallRyeConfigBuilder noDiscoverBuilder = new SmallRyeConfigBuilder()
                .setAddDiscoveredSources(false);
        SmallRyeConfig noDiscoverConfig = noDiscoverBuilder.build();

        boolean hasSystemPropsNoDiscover = false;
        boolean hasEnvVarsNoDiscover = false;
        for (ConfigSource cs : noDiscoverConfig.getConfigSources()) {
            if (cs.getClass().getName().equals("io.smallrye.config.SystemPropertiesConfigSource")) {
                hasSystemPropsNoDiscover = true;
            }
            if (cs.getClass().getName().equals("io.smallrye.config.EnvironmentVariablesConfigSource")) {
                hasEnvVarsNoDiscover = true;
            }
        }
        assertFalse("Config with addDiscoveredSources(false) must NOT contain the System properties source",
                hasSystemPropsNoDiscover);
        assertFalse("Config with addDiscoveredSources(false) must NOT contain the Environment variables source",
                hasEnvVarsNoDiscover);
    }
}
