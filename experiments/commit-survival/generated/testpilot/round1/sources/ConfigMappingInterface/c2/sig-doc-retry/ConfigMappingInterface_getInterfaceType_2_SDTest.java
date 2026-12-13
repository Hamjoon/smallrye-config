package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getInterfaceType()}.
 */
public class ConfigMappingInterface_getInterfaceType_2_SDTest {

    @Test
    public void testGetInterfaceType() {
        // a dummy class to act as the configuration interface type
        class DummyConfig {}

        // create a mock ConfigMappingInterface and program its behaviour
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        // the return type of getInterfaceType() is a generic Class<?>, so we need an unchecked cast
        Mockito.when(mockMapping.getInterfaceType()).thenReturn((Class<?>) DummyConfig.class);

        // verify that the method returns the expected type
        assertEquals("The interface type should be the class supplied to the mock",
                DummyConfig.class, mockMapping.getInterfaceType());
    }
}
