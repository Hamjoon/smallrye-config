package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;

/**
 * Tests for {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_SBDTest {

    @Test
    public void testRegisterConfigMappings() throws Exception {
        // Mock the SmallRyeConfig instance used by the method under test
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Prepare an empty set and a non‑empty set of ConfigClassWithPrefix
        Set<ConfigClassWithPrefix> emptySet = Collections.emptySet();

        Set<ConfigClassWithPrefix> nonEmptySet = new HashSet<>();
        ConfigClassWithPrefix dummyPrefix = Mockito.mock(ConfigClassWithPrefix.class);
        nonEmptySet.add(dummyPrefix);

        // Mock static methods of ConfigMappings so we can verify interactions with mapConfiguration
        try (MockedStatic<ConfigMappings> mocked = Mockito.mockStatic(ConfigMappings.class)) {
            // -----------------------------------------------------------------
            // 1. When the set is empty, mapConfiguration must NOT be invoked.
            // -----------------------------------------------------------------
            ConfigMappings.registerConfigMappings(config, emptySet);
            mocked.verify(() -> ConfigMappings.mapConfiguration(
                    any(SmallRyeConfig.class),
                    any(),
                    any()), never());

            // Reset the mock to clear previous interactions
            mocked.reset();

            // -----------------------------------------------------------------
            // 2. When the set is non‑empty, mapConfiguration must be invoked once
            //    with the supplied config, any SmallRyeConfigBuilder, and the same set.
            // -----------------------------------------------------------------
            ConfigMappings.registerConfigMappings(config, nonEmptySet);
            mocked.verify(() -> ConfigMappings.mapConfiguration(
                    eq(config),
                    any(),
                    eq(nonEmptySet)), times(1));
        }
    }
}
