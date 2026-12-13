package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getProperties()}.
 */
public class ConfigMappingInterface_getProperties_6_SBTest {

    @Test
    public void testGetProperties() throws Exception {
        // -----------------------------------------------------------------
        // Prepare two mock Property instances with distinct member names
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property propA = Mockito.mock(ConfigMappingInterface.Property.class);
        ConfigMappingInterface.Property propB = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(propA.getMemberName()).thenReturn("alpha");
        Mockito.when(propB.getMemberName()).thenReturn("beta");

        // -----------------------------------------------------------------
        // Create a ConfigMappingInterface mock that calls real methods.
        // The mock will be used only to invoke the concrete getProperties()
        // implementation while we inject the desired 'properties' field via
        // reflection.
        // -----------------------------------------------------------------
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class,
                Mockito.CALLS_REAL_METHODS);

        // -----------------------------------------------------------------
        // Stub getInterfaceType() – the real implementation uses it internally.
        // Returning any non‑null Class is sufficient for the test.
        // -----------------------------------------------------------------
        Mockito.when(mapping.getInterfaceType()).thenReturn(Object.class);

        // -----------------------------------------------------------------
        // Inject the Property[] into the private 'properties' field.
        // The field name used by SmallRye Config is "properties".
        // -----------------------------------------------------------------
        Field propsField = ConfigMappingInterface.class.getDeclaredField("properties");
        propsField.setAccessible(true);
        propsField.set(mapping, new ConfigMappingInterface.Property[] { propA, propB });

        // -----------------------------------------------------------------
        // Invoke the method under test.
        // -----------------------------------------------------------------
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // -----------------------------------------------------------------
        // Verify that the returned array contains exactly the two properties
        // we injected, regardless of order (the implementation uses a map).
        // -----------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertEquals("Result array length must be 2", 2, result.length);
        assertThat("Result must contain both properties",
                result, Matchers.arrayContainingInAnyOrder(propA, propB));
    }
}
