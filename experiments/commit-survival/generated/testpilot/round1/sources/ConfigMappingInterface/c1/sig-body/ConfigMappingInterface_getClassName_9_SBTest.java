package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ConfigMappingInterface_getClassName_9_SBTest {

    @Test
    public void testGetClassName() throws Exception {
        // Create an instance of ConfigMappingInterface via reflection (it has a no‑arg constructor)
        Constructor<ConfigMappingInterface> ctor = ConfigMappingInterface.class.getDeclaredConstructor();
        ctor.setAccessible(true);
        ConfigMappingInterface mappingInterface = ctor.newInstance();

        // Set the private field 'className' to a known value
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        String expectedClassName = "com.example.MyConfig";
        classNameField.set(mappingInterface, expectedClassName);

        // Invoke the method under test
        String actualClassName = mappingInterface.getClassName();

        // Verify that the returned value matches the one we set
        assertEquals("The class name returned by getClassName() should match the field value",
                expectedClassName, actualClassName);
    }
}
