package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Arrays;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_SBUTest {

    /** Dummy configuration interface used only for stubbing {@code getInterfaceType()} */
    @ConfigMapping(prefix = "dummy")
    interface DummyConfig {
    }

    @Test
    public void testGetProperties() throws Exception {
        // Create two mock Property instances
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("alpha");
        Mockito.when(propB.getMemberName()).thenReturn("beta");

        // Create a mock ConfigMappingInterface that calls real methods
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Stub the method that {@code getProperties()} internally uses
        Mockito.when(mapping.getInterfaceType()).thenReturn(DummyConfig.class);

        // Inject the mock properties array into the private field "properties"
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(mapping, new ConfigMappingInterface.Property[] { propA, propB });

        // Invoke the method under test
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // Verify the result contains exactly the two properties we injected
        assertNotNull("Result must not be null", result);
        assertEquals("Result array length must be 2", 2, result.length);

        // Use Hamcrest to assert that the member names are present (order is not guaranteed)
        assertThat(
                "Result must contain property with member name 'alpha' and 'beta'",
                Arrays.stream(result).map(ConfigMappingInterface.Property::getMemberName).toArray(),
                Matchers.arrayContainingInAnyOrder("alpha", "beta"));
    }
}
