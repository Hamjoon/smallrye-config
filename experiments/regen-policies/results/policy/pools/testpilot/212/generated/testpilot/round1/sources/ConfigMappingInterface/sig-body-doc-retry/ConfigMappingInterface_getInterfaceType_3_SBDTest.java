package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_3_SBDTest {

    @Test
    public void testGetInterfaceType() {
        // Arrange: create a mock ConfigMapping (the real value is not used by getInterfaceType)
        ConfigMapping mockConfigMapping = Mockito.mock(ConfigMapping.class);

        // The interface type we expect to be returned
        Class<?> expectedInterface = java.util.List.class;

        // Use any naming strategy – the actual value does not affect getInterfaceType()
        ConfigMapping.NamingStrategy namingStrategy = ConfigMapping.NamingStrategy.KEBAB_CASE;

        // Act: instantiate the ConfigMappingInterface (constructor is package‑private, accessible here)
        // The constructor signature is (Class<?> interfaceType, ConfigMapping configMapping,
        // ConfigMapping.NamingStrategy namingStrategy)
        ConfigMappingInterface configMappingInterface =
                new ConfigMappingInterface(expectedInterface, mockConfigMapping, namingStrategy);

        // Assert: getInterfaceType should return the exact class we supplied
        assertSame("The returned interface type should be the one supplied to the constructor",
                expectedInterface, configMappingInterface.getInterfaceType());
    }
}
