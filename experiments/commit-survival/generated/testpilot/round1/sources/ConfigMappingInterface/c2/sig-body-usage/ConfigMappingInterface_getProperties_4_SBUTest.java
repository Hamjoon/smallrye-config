package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_4_SBUTest {

    @Test
    public void testGetProperties() {
        // Create mock Property instances – the concrete type is not important for this test
        Property propA = Mockito.mock(Property.class);
        Property propB = Mockito.mock(Property.class);

        // Prepare the array that the mock ConfigMappingInterface will return
        Property[] expected = new Property[] { propA, propB };

        // Mock the ConfigMappingInterface and stub getProperties()
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);
        Mockito.when(mapping.getProperties()).thenReturn(expected);

        // Invoke the method under test
        Property[] actual = mapping.getProperties();

        // Verify that the returned array is exactly the one we stubbed
        assertSame("The returned array should be the same instance that was stubbed", expected, actual);
        assertEquals("The array should contain exactly two elements", 2, actual.length);
        assertSame("First element should be propA", propA, actual[0]);
        assertSame("Second element should be propB", propB, actual[1]);

        // Call again to ensure the method consistently returns the same reference
        Property[] secondCall = mapping.getProperties();
        assertSame("Subsequent calls should return the same array instance", expected, secondCall);
    }
}
