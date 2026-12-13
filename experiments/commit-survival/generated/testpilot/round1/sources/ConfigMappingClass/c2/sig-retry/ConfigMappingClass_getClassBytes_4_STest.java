package io.smallrye.config;

import io.smallrye.config.ConfigMappingClass;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingClass_getClassBytes_4_STest {

    @Test
    public void testGetClassBytes() throws Exception {
        // a sample byte array that would represent a generated class
        byte[] sample = new byte[]{0, 1, 2, 3, 4, 5};

        // -----------------------------------------------------------------
        // 1) Try to find a constructor that can accept the class name and the
        //    byte array (the real class may have additional parameters such as
        //    a ClassLoader).  We accept any extra parameters and will pass
        //    `null` for them.
        // -----------------------------------------------------------------
        Constructor<?> suitableCtor = null;
        for (Constructor<?> c : ConfigMappingClass.class.getDeclaredConstructors()) {
            Class<?>[] params = c.getParameterTypes();
            boolean hasString = false;
            boolean hasBytes = false;
            for (Class<?> p : params) {
                if (p == String.class) hasString = true;
                if (p == byte[].class) hasBytes = true;
            }
            if (hasString && hasBytes) {
                suitableCtor = c;
                break;
            }
        }

        ConfigMappingClass instance;

        if (suitableCtor != null) {
            // Build the argument list: put the String and byte[] in the right
            // positions, fill the rest with null.
            Class<?>[] paramTypes = suitableCtor.getParameterTypes();
            Object[] args = new Object[paramTypes.length];
            for (int i = 0; i < paramTypes.length; i++) {
                if (paramTypes[i] == String.class) {
                    args[i] = "TestClass";
                } else if (paramTypes[i] == byte[].class) {
                    args[i] = sample;
                } else {
                    args[i] = null; // any extra parameter (e.g., ClassLoader) can be null
                }
            }
            suitableCtor.setAccessible(true);
            instance = (ConfigMappingClass) suitableCtor.newInstance(args);
        } else {
            // -----------------------------------------------------------------
            // 2) If no such constructor exists, fall back to a no‑arg constructor
            //    (if present) and set the private `classBytes` field directly.
            // -----------------------------------------------------------------
            Constructor<ConfigMappingClass> noArgCtor = ConfigMappingClass.class.getDeclaredConstructor();
            noArgCtor.setAccessible(true);
            instance = noArgCtor.newInstance();

            // locate the private field that stores the bytes (its name is
            // `classBytes` in the current implementation, but we also try a few
            // alternatives just in case)
            Field bytesField = null;
            List<String> possibleNames = List.of("classBytes", "bytes", "classData");
            for (String name : possibleNames) {
                try {
                    bytesField = ConfigMappingClass.class.getDeclaredField(name);
                    break;
                } catch (NoSuchFieldException ignored) {
                }
            }
            assertNotNull("Unable to locate the field that holds the class bytes", bytesField);
            bytesField.setAccessible(true);
            bytesField.set(instance, sample);
        }

        // -----------------------------------------------------------------
        // 3) Invoke the method under test
        // -----------------------------------------------------------------
        byte[] result = instance.getClassBytes();

        // -----------------------------------------------------------------
        // 4) Verify the contract: the returned array must be the exact same
        //    instance that we supplied (no defensive copy) and its contents
        //    must match.
        // -----------------------------------------------------------------
        assertArrayEquals("Returned byte array should match the one supplied to the constructor",
                sample, result);
        assertSame("Returned byte array should be the same instance supplied", sample, result);
    }
}
