package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_SBTest {

    @Test
    public void testGetClassInternalName() throws Exception {
        // Create a mock that calls real default methods
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // The default implementation of getClassInternalName() uses the internal
        // field "className".  Stubbing the getter is not enough, we have to set the
        // field value directly via reflection.
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(mapping, "org.example.MyConfig");

        // Invoke the method under test
        String internalName = mapping.getClassInternalName();

        // Verify that the dot‑separated name is correctly converted to the internal form
        assertEquals("org/example/MyConfig", internalName);
    }
}
