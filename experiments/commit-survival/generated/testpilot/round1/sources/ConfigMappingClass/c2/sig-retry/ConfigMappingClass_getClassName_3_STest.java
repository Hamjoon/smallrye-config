package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.Comparator;

import static org.junit.Assert.assertEquals;

public class ConfigMappingClass_getClassName_3_STest {

    @Test
    public void testGetClassName() throws Exception {
        // Find the constructor with the fewest parameters (any constructor will do for this test)
        Constructor<?> ctor = Arrays.stream(ConfigMappingClass.class.getDeclaredConstructors())
                .min(Comparator.comparingInt(Constructor::getParameterCount))
                .orElseThrow(() -> new AssertionError("No constructors found for ConfigMappingClass"));
        ctor.setAccessible(true);

        // Prepare a suitable argument array (all nulls) for the selected constructor
        Object[] args = new Object[ctor.getParameterCount()];
        // All elements are already null, which is acceptable for reference‑type parameters

        // Instantiate the class
        ConfigMappingClass mappingClass = (ConfigMappingClass) ctor.newInstance(args);

        // Inject the desired class name via reflection
        Field classNameField = ConfigMappingClass.class.getDeclaredField("className");
        classNameField.setAccessible(true);
        classNameField.set(mappingClass, "com.example.MyConfig");

        // Verify that getClassName() returns the value we supplied.
        assertEquals("com.example.MyConfig", mappingClass.getClassName());
    }
}
