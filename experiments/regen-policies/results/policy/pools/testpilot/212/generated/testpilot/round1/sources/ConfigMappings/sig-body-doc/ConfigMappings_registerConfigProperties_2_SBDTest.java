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
 */
public class ConfigMappings_registerConfigProperties_2_SBDTest {

    @Test
    public void testRegisterConfigProperties() {
        // Arrange: a mocked SmallRyeConfig and an empty set of ConfigClass instances.
        SmallRyeConfig config = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClass> emptyConfigClasses = Collections.emptySet();

        // Act & Assert: the method should complete without throwing any exception.
        try {
            ConfigMappings.registerConfigProperties(config, emptyConfigClasses);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception for an empty set: " + e);
        }
    }
}
