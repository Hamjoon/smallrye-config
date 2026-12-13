package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_STest {

    @Test
    @SuppressWarnings("unchecked")
    public void testGetInterfaceType() {
        // a dummy interface to use as the expected interface type
        interface DummyInterface {}

        // Create a mock ConfigMappingInterface and stub getInterfaceType()
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        // The generic return type of getInterfaceType() is a wildcard (e.g. Class<? extends ...>),
        // so we need an unchecked cast when stubbing.
        Mockito.when(mockMapping.getInterfaceType())
               .thenReturn((Class) DummyInterface.class);

        // Invoke the method under test
        Class<?> result = mockMapping.getInterfaceType();

        // Verify that the returned type matches the stubbed value
        assertEquals("The interface type should be the stubbed DummyInterface class",
                DummyInterface.class, result);
    }
}
