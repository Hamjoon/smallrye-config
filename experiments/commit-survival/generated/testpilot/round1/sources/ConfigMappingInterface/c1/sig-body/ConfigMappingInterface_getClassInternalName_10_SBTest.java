package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.assertEquals;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_SBTest {

    @Test
    public void testGetClassInternalName() {
        // Create a mock that calls real default methods
        ConfigMappingInterface mapping = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);
        // Stub the method that provides the class name used by the default implementation
        Mockito.when(mapping.getClassName()).thenReturn("org.example.MyConfig");

        // Invoke the method under test
        String internalName = mapping.getClassInternalName();

        // Verify that the dot‑separated name is correctly converted to the internal form
        assertEquals("org/example/MyConfig", internalName);
    }
}
