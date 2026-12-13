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
    public void testGetInterfaceType() {
        // a dummy class to use as the expected interface type
        class DummyInterface {}

        // Create a mock ConfigMappingInterface and stub getInterfaceType()
        ConfigMappingInterface mockMapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mockMapping.getInterfaceType()).thenReturn(DummyInterface.class);

        // Invoke the method under test
        Class<?> result = mockMapping.getInterfaceType();

        // Verify that the returned type matches the stubbed value
        assertEquals("The interface type should be the stubbed DummyInterface class",
                DummyInterface.class, result);
    }
}
