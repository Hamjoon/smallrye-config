package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_SBUTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create two mock Property instances
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("alpha");
        Mockito.when(propB.getMemberName()).thenReturn("beta");

        // Create a mock ConfigMappingInterface that calls real methods
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Inject the mock properties array into the private field "properties"
        // (the field name is taken from the source snippet)
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(mapping, new ConfigMappingInterface.Property[] { propA, propB });

        // Invoke the method under test
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // Verify the result contains exactly the two properties we injected
        assertNotNull("Result must not be null", result);
        assertEquals("Result array length must be 2", 2, result.length);

        // Use Hamcrest to assert that the member names are present (order is not guaranteed)
        assertThat("Result must contain property with member name 'alpha'",
                java.util.Arrays.stream(result).map(ConfigMappingInterface.Property::getMemberName).toArray(),
                Matchers.arrayContainingInAnyOrder("alpha", "beta"));
    }
}
