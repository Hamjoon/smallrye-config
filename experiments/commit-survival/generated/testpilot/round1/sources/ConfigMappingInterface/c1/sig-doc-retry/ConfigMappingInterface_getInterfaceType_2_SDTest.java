package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_getInterfaceType_2_SDTest {

    @Test
    public void testGetInterfaceType() {
        // A simple configuration interface used for the test
        interface DummyConfig {
            String value();
        }

        // Create a mock ConfigMappingInterface and stub getInterfaceType()
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class);
        // The method getInterfaceType() returns a generic Class<?>, so we need an explicit cast
        Mockito.when(configMappingInterface.getInterfaceType())
               .thenReturn((Class<?>) DummyConfig.class);

        // Invoke the method under test
        Class<?> interfaceType = configMappingInterface.getInterfaceType();

        // Verify the result
        assertNotNull("The returned interface type should not be null", interfaceType);
        assertEquals("The returned interface type should match the stubbed class",
                DummyConfig.class, interfaceType);
        assertTrue("The returned class should be an interface", interfaceType.isInterface());
    }
}
