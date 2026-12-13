package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests {@link ConfigMappings#registerConfigMappings(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigMappings_1_SDTest {

    @Test
    public void testRegisterConfigMappings() {
        // Arrange: mock the SmallRyeConfig and prepare a single ConfigClassWithPrefix entry
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        ConfigMappings.ConfigClassWithPrefix entry =
                new ConfigMappings.ConfigClassWithPrefix(ConfigMappingInterface.class, "my.prefix");
        Set<ConfigMappings.ConfigClassWithPrefix> configClasses = Collections.singleton(entry);

        // Act: invoke the method under test
        try {
            ConfigMappings.registerConfigMappings(config, configClasses);
        } catch (Exception e) {
            fail("registerConfigMappings threw an unexpected exception: " + e);
        }

        // Assert: verify that the config was asked to register the mapping with the correct class and prefix
        Mockito.verify(config).registerConfigMapping(ConfigMappingInterface.class, "my.prefix");
        // No other interactions should have occurred
        Mockito.verifyNoMoreInteractions(config);
    }
}
