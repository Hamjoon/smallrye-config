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
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test verifies that the method returns the properties defined on the instance
 * when there are no super‑interface properties to merge, and that the returned
 * array contains exactly the properties that were set via reflection.
 */
public class ConfigMappingInterface_getProperties_5_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // Create a mock ConfigMappingInterface that calls real methods
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Create two mock Property objects
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("alpha");
        Mockito.when(propB.getMemberName()).thenReturn("beta");

        // Inject the mock properties array into the private 'properties' field of the mock
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(config, new ConfigMappingInterface.Property[] { propA, propB });

        // Invoke the method under test
        ConfigMappingInterface.Property[] result = config.getProperties();

        // Verify the result contains exactly the two properties we injected
        assertNotNull("Result must not be null", result);
        assertEquals("Result array length must be 2", 2, result.length);
        assertThat("Result must contain both properties", result,
                Matchers.arrayContainingInAnyOrder(propA, propB));

        // Additionally, verify that the member names are as expected
        assertEquals("alpha", result[0].getMemberName());
        assertEquals("beta", result[1].getMemberName());
    }
}
