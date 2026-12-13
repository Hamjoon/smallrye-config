package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getClassName_3_SBTest {

    @Test
    public void testGetClassName() {
        // Arrange: create an instance with a known interface name
        String expectedInterfaceName = "com.example.MyConfig";
        ConfigMappingClass configMapping = new ConfigMappingClass(expectedInterfaceName);

        // Act: retrieve the class name via the method under test
        String actualClassName = configMapping.getClassName();

        // Assert: the returned value must be exactly the interface name supplied at construction
        assertEquals("The class name should match the interface name provided to the constructor",
                     expectedInterfaceName, actualClassName);
    }
}
