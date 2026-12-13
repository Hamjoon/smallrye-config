package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddSystemSources(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddSystemSources_64_SBTest {

    @Test
    public void testSetAddSystemSources() {
        // -----------------------------------------------------------------
        // 1. Builder with system sources disabled – they must NOT be present.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithoutSystem = new SmallRyeConfigBuilder()
                .setAddSystemSources(false);
        SmallRyeConfig configWithoutSystem = builderWithoutSystem.build();

        List<String> namesWithoutSystem = new ArrayList<>();
        for (ConfigSource cs : configWithoutSystem.getConfigSources()) {
            namesWithoutSystem.add(cs.getName());
        }

        assertThat("System properties source must be absent when disabled",
                namesWithoutSystem, not(hasItem("System properties")));
        assertThat("Environment variables source must be absent when disabled",
                namesWithoutSystem, not(hasItem("Environment variables")));

        // -----------------------------------------------------------------
        // 2. Builder with default behaviour (system sources enabled) – they must be present.
        // -----------------------------------------------------------------
        SmallRyeConfigBuilder builderWithSystem = new SmallRyeConfigBuilder(); // default = true
        SmallRyeConfig configWithSystem = builderWithSystem.build();

        List<String> namesWithSystem = new ArrayList<>();
        for (ConfigSource cs : configWithSystem.getConfigSources()) {
            namesWithSystem.add(cs.getName());
        }

        assertThat("System properties source must be present by default",
                namesWithSystem, hasItem("System properties"));
        assertThat("Environment variables source must be present by default",
                namesWithSystem, hasItem("Environment variables"));
    }
}
