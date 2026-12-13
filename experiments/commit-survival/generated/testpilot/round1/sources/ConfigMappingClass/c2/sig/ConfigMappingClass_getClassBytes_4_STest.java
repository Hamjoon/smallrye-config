package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

public class ConfigMappingClass_getClassBytes_4_STest {

    @Test
    public void testGetClassBytes() throws Exception {
        // Prepare a sample byte array that would represent a generated class
        byte[] sample = new byte[] {0, 1, 2, 3, 4, 5};

        // Find a suitable constructor (either (String, byte[]) or (byte[]))
        Constructor<?> ctor = null;
        for (Constructor<?> c : ConfigMappingClass.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            if (params.length == 2 && params[0] == String.class && params[1] == byte[].class) {
                ctor = c;
                break;
            } else if (params.length == 1 && params[0] == byte[].class) {
                ctor = c;
                break;
            }
        }
        assertNotNull("No suitable constructor found for ConfigMappingClass", ctor);
        ctor.setAccessible(true);

        // Instantiate the class using the discovered constructor
        ConfigMappingClass instance;
        if (ctor.getParameterCount() == 2) {
            instance = (ConfigMappingClass) ctor.newInstance("TestClass", sample);
        } else {
            instance = (ConfigMappingClass) ctor.newInstance(sample);
        }

        // Invoke the method under test
        byte[] result = instance.getClassBytes();

        // Verify that the returned array matches the one supplied at construction
        assertArrayEquals("Returned byte array should match the one supplied to the constructor", sample, result);
        // Also verify that the same instance is returned (no defensive copy)
        assertSame("Returned byte array should be the same instance supplied", sample, result);
    }
}
