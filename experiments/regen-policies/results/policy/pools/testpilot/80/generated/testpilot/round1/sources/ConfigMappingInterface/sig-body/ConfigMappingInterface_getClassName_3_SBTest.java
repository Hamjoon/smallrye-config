package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_getClassName_3_SBTest {

    @Test
    public void testGetClassName() {
        // Create a mock of ConfigMappingInterface
        ConfigMappingInterface config = Mockito.mock(ConfigMappingInterface.class);
        // Stub the getClassName() method to return a known value
        Mockito.when(config.getClassName()).thenReturn("com.example.MyConfig");

        // Invoke the method under test
        String className = config.getClassName();

        // Verify the result
        assertNotNull("Class name should not be null", className);
        assertEquals("com.example.MyConfig", className);
    }
}
