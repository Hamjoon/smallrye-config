package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

public class ConfigMappingClass_getClassName_3_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create a mock that calls real methods
        ConfigMappingClass configMapping = Mockito.mock(ConfigMappingClass.class, Mockito.CALLS_REAL_METHODS);

        // Use reflection to set the private field that backs getClassName()
        Field interfaceNameField = ConfigMappingClass.class.getDeclaredField("interfaceName");
        interfaceNameField.setAccessible(true);
        String expectedName = "com.example.MyConfig";
        interfaceNameField.set(configMapping, expectedName);

        // Invoke the method under test
        String actualName = configMapping.getClassName();

        // Verify the result
        assertEquals(expectedName, actualName);
    }
}
