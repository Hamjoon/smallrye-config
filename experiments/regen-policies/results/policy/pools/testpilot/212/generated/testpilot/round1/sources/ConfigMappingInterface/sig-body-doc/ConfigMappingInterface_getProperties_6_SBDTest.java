package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests the default implementation of {@link ConfigMappingInterface#getProperties()}.
 * The test creates a minimal concrete instance of {@code ConfigMappingInterface},
 * injects a mocked {@code Property} via reflection and verifies that the
 * {@code getProperties()} method returns the injected property.
 */
public class ConfigMappingInterface_getProperties_6_SBDTest {

    @Test
    public void testGetProperties() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a minimal concrete instance of ConfigMappingInterface.
        //    The class is abstract, so we provide an anonymous subclass that
        //    supplies the required abstract methods with dummy implementations.
        // --------------------------------------------------------------------
        ConfigMappingInterface mapping = new ConfigMappingInterface() {
            @Override
            public String prefix() {
                return "";
            }

            @Override
            public Class<?> getInterfaceClass() {
                return this.getClass();
            }

            @Override
            public ConfigMapping getConfigMapping() {
                return null;
            }
        };

        // --------------------------------------------------------------------
        // 2. Create a mock Property and configure its behaviour.
        // --------------------------------------------------------------------
        ConfigMappingInterface.Property mockProperty = Mockito.mock(ConfigMappingInterface.Property.class);
        Mockito.when(mockProperty.getMemberName()).thenReturn("mockMember");

        // --------------------------------------------------------------------
        // 3. Inject the mock Property array into the private 'properties' field
        //    of the ConfigMappingInterface instance using reflection.
        // --------------------------------------------------------------------
        Field propertiesField = ConfigMappingInterface.class.getDeclaredField("properties");
        propertiesField.setAccessible(true);
        propertiesField.set(mapping, new ConfigMappingInterface.Property[] { mockProperty });

        // --------------------------------------------------------------------
        // 4. Invoke the method under test.
        // --------------------------------------------------------------------
        ConfigMappingInterface.Property[] result = mapping.getProperties();

        // --------------------------------------------------------------------
        // 5. Verify the result contains exactly the injected property.
        // --------------------------------------------------------------------
        assertNotNull("Result must not be null", result);
        assertEquals("Exactly one property should be returned", 1, result.length);
        assertSame("Returned property must be the injected mock", mockProperty, result[0]);
        assertEquals("Member name must match the stubbed value",
                "mockMember", result[0].getMemberName());
    }
}
