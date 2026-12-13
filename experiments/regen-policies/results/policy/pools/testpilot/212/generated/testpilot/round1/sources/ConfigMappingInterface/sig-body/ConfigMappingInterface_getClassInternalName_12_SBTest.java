package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

public class ConfigMappingInterface_getClassInternalName_12_SBTest {

    @Test
    public void testGetClassInternalName() throws Exception {
        // Create an anonymous subclass instance of ConfigMappingInterface
        ConfigMappingInterface instance = new ConfigMappingInterface() {};

        // Use reflection to set the private (or package‑private) field 'className'
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(instance, "com.example.FooBar");

        // Call the method under test
        String internalName = instance.getClassInternalName();

        // Verify that the dot notation is correctly converted to slash notation
        assertEquals("com/example/FooBar", internalName);
    }
}
