package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_3_SBDTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create a mock that calls real methods (so getClassName() will execute the actual code)
        ConfigMappingInterface configMappingInterface = Mockito.mock(ConfigMappingInterface.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to inject a known value into the private 'className' field
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedClassName = "MyConfig123Impl";
        classNameField.set(configMappingInterface, expectedClassName);

        // Verify that getClassName() returns the injected value
        String actualClassName = configMappingInterface.getClassName();
        assertEquals("The class name returned by getClassName() should match the injected value.", expectedClassName, actualClassName);
    }
}
