package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_SBTest {

    // A minimal config‑mapping interface – it does not need any methods for this test.
    @io.smallrye.config.ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testRegisterConfigMappings() {
        // --------------------------------------------------------------------
        // 1. Verify that an empty set of ConfigClassWithPrefix does nothing
        // --------------------------------------------------------------------
        SmallRyeConfig emptyConfig = new SmallRyeConfigBuilder().build();
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // should complete without throwing any exception
        ConfigMappings.registerConfigMappings(emptyConfig, emptySet);

        // --------------------------------------------------------------------
        // 2. Verify that a non‑empty set is accepted and also completes
        // --------------------------------------------------------------------
        SmallRyeConfig nonEmptyConfig = new SmallRyeConfigBuilder().build();

        // Build a real ConfigClassWithPrefix instance – the constructor used by
        // ConfigMappings is (Class<?> configClass, String prefix)
        ConfigClassWithPrefix cfgClass = new ConfigClassWithPrefix(DummyConfig.class, "dummy");
        Set<ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        nonEmptySet.add(cfgClass);

        // The call should not throw ConfigValidationException; any other
        // unexpected exception will cause the test to fail.
        ConfigMappings.registerConfigMappings(nonEmptyConfig, nonEmptySet);

        // Simple sanity check – the config object is still non‑null.
        assertNotNull("Config instance must remain non‑null after registration", nonEmptyConfig);
    }
}
