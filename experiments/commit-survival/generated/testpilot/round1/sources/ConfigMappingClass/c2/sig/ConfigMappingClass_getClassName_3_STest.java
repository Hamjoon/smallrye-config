package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingClass_getClassName_3_STest {

    @Test
    public void testGetClassName() throws Exception {
        // Try to instantiate ConfigMappingClass using a constructor that accepts the class name.
        // If such a constructor does not exist, fall back to reflection on a no‑arg constructor.
        ConfigMappingClass mappingClass;
        try {
            // Preferred: a constructor that directly sets the class name.
            java.lang.reflect.Constructor<ConfigMappingClass> ctor =
                    ConfigMappingClass.class.getDeclaredConstructor(String.class);
            ctor.setAccessible(true);
            mappingClass = ctor.newInstance("com.example.MyConfig");
        } catch (NoSuchMethodException e) {
            // Fallback: use the default constructor and set the private field via reflection.
            java.lang.reflect.Constructor<ConfigMappingClass> defaultCtor =
                    ConfigMappingClass.class.getDeclaredConstructor();
            defaultCtor.setAccessible(true);
            mappingClass = defaultCtor.newInstance();

            java.lang.reflect.Field classNameField = ConfigMappingClass.class.getDeclaredField("className");
            classNameField.setAccessible(true);
            classNameField.set(mappingClass, "com.example.MyConfig");
        }

        // Verify that getClassName() returns the value we supplied.
        assertEquals("com.example.MyConfig", mappingClass.getClassName());
    }
}
