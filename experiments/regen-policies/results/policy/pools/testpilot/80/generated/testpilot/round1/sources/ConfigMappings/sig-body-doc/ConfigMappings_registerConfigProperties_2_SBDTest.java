package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.Set;

/**
 * Tests for {@link ConfigMappings#registerConfigProperties(SmallRyeConfig, Set)}.
 * The test verifies that invoking the method with an empty set of
 * {@code ConfigClassWithPrefix} does not throw any exception.
 */
public class ConfigMappings_registerConfigProperties_2_SBDTest {

    @Test
    public void testRegisterConfigProperties() {
        // Arrange: a mock SmallRyeConfig and an empty set of ConfigClassWithPrefix
        SmallRyeConfig mockConfig = Mockito.mock(SmallRyeConfig.class);
        Set<ConfigClassWithPrefix> emptyConfigClasses = Collections.emptySet();

        // Act & Assert: the method should complete without throwing any exception
        try {
            ConfigMappings.registerConfigProperties(mockConfig, emptyConfigClasses);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception: " + e);
        }

        // If we reach this point, the method behaved as expected
        assertTrue(true);
    }
}
