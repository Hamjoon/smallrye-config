package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ConfigMappings_registerConfigMappings_1_SBDTest {

    @Test
    public void testRegisterConfigMappings() {
        // Mock the static methods of ConfigMappings, but let the real implementation of
        // registerConfigMappings be executed (CALLS_REAL_METHODS).
        try (MockedStatic<ConfigMappings> mocked = Mockito.mockStatic(ConfigMappings.class,
                Mockito.CALLS_REAL_METHODS)) {

            // -----------------------------------------------------------------
            // 1. Verify that when the set of ConfigMapping is empty, mapConfiguration
            //    is NOT invoked.
            // -----------------------------------------------------------------
            SmallRyeConfig configMockEmpty = Mockito.mock(SmallRyeConfig.class);
            Set<ConfigMapping> emptySet = Collections.emptySet();

            ConfigMappings.registerConfigMappings(configMockEmpty, emptySet);

            // mapConfiguration should never be called for an empty set
            mocked.verify(() -> ConfigMappings.mapConfiguration(
                    Mockito.any(SmallRyeConfig.class),
                    Mockito.any(SmallRyeConfigBuilder.class),
                    Mockito.<Set<ConfigMapping>>any()), Mockito.never());

            // -----------------------------------------------------------------
            // 2. Verify that when the set contains at least one ConfigMapping,
            //    mapConfiguration is invoked exactly once with the same arguments.
            // -----------------------------------------------------------------
            SmallRyeConfig configMockNonEmpty = Mockito.mock(SmallRyeConfig.class);
            ConfigMapping dummyConfigMapping = Mockito.mock(ConfigMapping.class);
            Set<ConfigMapping> nonEmptySet = new HashSet<>();
            nonEmptySet.add(dummyConfigMapping);

            ConfigMappings.registerConfigMappings(configMockNonEmpty, nonEmptySet);

            // mapConfiguration should be called once with the provided config and set
            mocked.verify(() -> ConfigMappings.mapConfiguration(
                    configMockNonEmpty,
                    Mockito.any(SmallRyeConfigBuilder.class),
                    nonEmptySet), Mockito.times(1));
        }
    }
}
