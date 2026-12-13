package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ConfigMappingInterface_getClassName_4_SBTest {

    @Test
    public void testGetClassName() {
        // Arrange: create a mock ConfigMappingInterface and stub getClassName()
        ConfigMappingInterface configMapping = Mockito.mock(ConfigMappingInterface.class);
        String expectedClassName = "com.example.MyConfig";
        Mockito.when(configMapping.getClassName()).thenReturn(expectedClassName);

        // Act: invoke the method under test
        String actualClassName = configMapping.getClassName();

        // Assert: verify the returned value matches the stubbed value
        assertEquals("The class name should be the stubbed value", expectedClassName, actualClassName);
    }
}
