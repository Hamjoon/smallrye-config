package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.SmallRyeConfig;
import java.util.Collections;
import java.util.Set;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappings_registerConfigProperties_2_STest {

    @Test
    public void testRegisterConfigProperties() {
        // Arrange: a mock SmallRyeConfig and an empty set of ConfigClassWithPrefix
        SmallRyeConfig config = org.mockito.Mockito.mock(SmallRyeConfig.class);
        Set<ConfigMappings.ConfigClassWithPrefix> emptySet = Collections.emptySet();

        // Act & Assert: the method should complete without throwing any exception
        try {
            ConfigMappings.registerConfigProperties(config, emptySet);
        } catch (Exception e) {
            fail("registerConfigProperties threw an unexpected exception: " + e);
        }

        // If we reach this point the test passes – the method handled an empty set gracefully.
        assertTrue(true);
    }
}
