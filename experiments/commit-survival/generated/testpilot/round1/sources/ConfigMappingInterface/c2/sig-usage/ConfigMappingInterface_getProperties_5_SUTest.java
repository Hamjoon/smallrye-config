package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ConfigMappingInterface_getProperties_5_SUTest {

    @Test
    public void testGetProperties() {
        // ----- arrange -------------------------------------------------------
        // Create two dummy Property instances (they are just placeholders for the test)
        Property propA = mock(Property.class);
        Property propB = mock(Property.class);
        Property[] expectedWhenSuperIncluded = new Property[] { propA, propB };
        Property[] expectedWhenSuperExcluded = new Property[0];

        // Mock a ConfigMappingInterface instance
        ConfigMappingInterface mapping = mock(ConfigMappingInterface.class);

        // Stub the getProperties(boolean) method for both possible flag values
        when(mapping.getProperties(true)).thenReturn(expectedWhenSuperIncluded);
        when(mapping.getProperties(false)).thenReturn(expectedWhenSuperExcluded);

        // ----- act -----------------------------------------------------------
        Property[] actualWhenSuperIncluded = mapping.getProperties(true);
        Property[] actualWhenSuperExcluded = mapping.getProperties(false);

        // ----- assert --------------------------------------------------------
        // Verify that the returned arrays match the stubbed expectations
        assertArrayEquals("When includeSuper is true the returned properties must match the stubbed array",
                expectedWhenSuperIncluded, actualWhenSuperIncluded);
        assertArrayEquals("When includeSuper is false the returned properties must match the stubbed array",
                expectedWhenSuperExcluded, actualWhenSuperExcluded);

        // Verify that the mock was called with the correct arguments
        verify(mapping).getProperties(true);
        verify(mapping).getProperties(false);
        verifyNoMoreInteractions(mapping);
    }
}
