package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test creates a concrete instance of {@code ConfigMappingInterface},
 * injects a mocked {@code Property} via the constructor and verifies that the
 * {@code getProperties()} method returns the injected property.
 */
public class ConfigMappingInterface_getProperties_6_SBDTest {

    @Test
    public void testGetProperties() {
        // --------------------------------------------------------------------
        // 1. Create a mock Property and configure its behaviour.
        // --------------------------------------------------------------------
        ConfigMappingInterface.Property mockProperty = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(mockProperty.getMemberName()).thenReturn("mockMember");

        // --------------------------------------------------------------------
        // 2. Instantiate a concrete ConfigMappingInterface using its package‑private
        //    constructor. The constructor signature is:
        //    ConfigMappingInterface(Class<?>, ConfigMappingInterface[], Property[])
        // --------------------------------------------------------------------
        ConfigMappingInterface mapping = new ConfigMappingInterface(
                ConfigMappingInterface.class,               // interface class
                new ConfigMappingInterface[0],              // no parent mappings
                new ConfigMappingInterface.Property[]{mockProperty} // the property we want to expose
        );

        // --------------------------------------------------------------------
        // 3. Invoke the method under test.
        // --------------------------------------------------------------------
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // --------------------------------------------------------------------
        // 4. Verify the result contains exactly the injected property.
        // --------------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one property should be returned", 1, result.length);
        assertSame("Returned property must be the injected mock", mockProperty, result[0]);
        assertEquals("Member name must match the stubbed value",
                "mockMember", result[0].getMemberName());
    }
}
