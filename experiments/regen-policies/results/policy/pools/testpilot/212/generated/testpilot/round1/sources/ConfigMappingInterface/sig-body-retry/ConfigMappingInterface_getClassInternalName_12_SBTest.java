package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;

public class ConfigMappingInterface_getClassInternalName_12_SBTest {

    @Test
    public void testGetClassInternalName() throws Exception {
        // -----------------------------------------------------------------
        // Create an instance of the final ConfigMappingInterface using its
        // (non‑public) constructor. The constructor signature is:
        //   ConfigMappingInterface(Class<?> configClass,
        //                          ConfigMappingInterface[] parents,
        //                          ConfigMappingInterface.Property[] properties)
        // -----------------------------------------------------------------
        Constructor<ConfigMappingInterface> ctor =
                ConfigMappingInterface.class.getDeclaredConstructor(
                        Class.class,
                        ConfigMappingInterface[].class,
                        ConfigMappingInterface.Property[].class);
        ctor.setAccessible(true);

        ConfigMappingInterface instance = ctor.newInstance(
                Object.class,                                 // configClass – any class works
                new ConfigMappingInterface[0],               // parents – empty array
                new ConfigMappingInterface.Property[0]);     // properties – empty array

        // -----------------------------------------------------------------
        // Set the private (or package‑private) field 'className' to a known value.
        // -----------------------------------------------------------------
        Field classNameField = ConfigMappingInterface.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(instance, "com.example.FooBar");

        // -----------------------------------------------------------------
        // Call the method under test.
        // -----------------------------------------------------------------
        String internalName = instance.getClassInternalName();

        // -----------------------------------------------------------------
        // Verify that the dot notation is correctly converted to slash notation.
        // -----------------------------------------------------------------
        assertEquals("com/example/FooBar", internalName);
    }
}
