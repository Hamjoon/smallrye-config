package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMapping;   // corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 */
public class ConfigMappings_registerConfigProperties_2_SDTest {

    @ConfigMapping(prefix = "dummy")   // corrected annotation
    public interface DummyConfig {
        // no methods needed for the test
    }

    @Test
    public void testRegisterConfigProperties() {
        // Arrange: mock the SmallRyeConfig that will receive the registration call
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);

        // Build the Set<ConfigClassWithPrefix> expected by the method under test
        Set<ConfigClassWithPrefix> configClasses = new HashSet<>();
        configClasses.add(new ConfigClassWithPrefix(DummyConfig.class, "dummy"));

        // Act: invoke the method under test
        try {
            ConfigMappings.registerConfigProperties(config, configClasses);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception: " + e);
        }

        // Assert: verify that the SmallRyeConfig mock received the expected registration call
        // The actual ConfigMappings implementation registers each class via SmallRyeConfig#registerConfigProperties
        Mockito.verify(config).registerConfigProperties(DummyConfig.class, "dummy");
    }
}
