package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ConfigMappingInterface#getClassInternalName()}.
 */
public class ConfigMappingInterface_getClassInternalName_10_SBTest {

    @Test
    public void testGetClassInternalName() {
        // Create a mock that calls real default methods
        ConfigMappingInterface cfg = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Stub the method that supplies the class name used by the default implementation
        Mockito.when(cfg.getClassName()).thenReturn("com.example.MyConfig");

        // Invoke the method under test
        String internalName = cfg.getClassInternalName();

        // Verify that the '.' characters are correctly replaced with '/'
        assertEquals("com/example/MyConfig", internalName);
    }
}
