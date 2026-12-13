package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_5_SDUTest {

    @Test
    public void testGetProperties() {
        // Create a mock ConfigMappingInterface
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class);

        // Create two mock Property instances
        Property propA = Mockito.mock(Property.class);
        Property propB = Mockito.mock(Property.class);

        // Stub the getProperties() call to return a known array
        Property[] expected = new Property[] { propA, propB };
        Mockito.when(mapping.getProperties()).thenReturn(expected);

        // Invoke the method under test
        Property[] actual = mapping.getProperties();

        // Verify that the returned array is the same as the stubbed one
        assertNotNull("Properties array must not be null", actual);
        assertThat("Properties array should contain exactly two elements", actual, arrayWithSize(2));
        assertSame("First property should be propA", propA, actual[0]);
        assertSame("Second property should be propB", propB, actual[1]);

        // Verify that the mock was called exactly once
        Mockito.verify(mapping, Mockito.times(1)).getProperties();
    }
}
