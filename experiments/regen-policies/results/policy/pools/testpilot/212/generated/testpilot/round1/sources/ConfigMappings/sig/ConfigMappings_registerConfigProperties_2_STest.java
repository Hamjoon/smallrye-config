package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClass;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Collections;
import java.util.Set;

import static org.junit.Assert.fail;

/**
 * Tests for {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 *
 * This test verifies that invoking the method with an empty set of {@link ConfigClass}
 * instances does not result in any exception being thrown.
 */
public class ConfigMappings_registerConfigProperties_2_STest {

    @Test
    public void testRegisterConfigProperties() {
        // Arrange: a mock SmallRyeConfig and an empty set of ConfigClass objects.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClass> configClasses = Collections.emptySet();

        // Act & Assert: the method should complete without throwing any exception.
        try {
            ConfigMappings.registerConfigProperties(config, configClasses);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception: " + e);
        }
    }
}
