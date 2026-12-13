package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.Map;

public class ConfigMappingInterface_typeOfParameter_14_STest {

    // Helper class containing a parameterized field we can reflect on
    private static class Dummy {
        // The field we will inspect – a Map with known generic arguments
        Map<String, Integer> map;
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // Obtain the AnnotatedType for the field 'map'
        Field field = Dummy.class.getDeclaredField("map");
        AnnotatedType annotatedType = field.getAnnotatedType();

        // Extract the first generic argument (String)
        AnnotatedType firstArg = ConfigMappingInterface.typeOfParameter(annotatedType, 0);
        assertNotNull("First generic argument should not be null", firstArg);
        assertEquals("First generic argument should be String", String.class, firstArg.getType());

        // Extract the second generic argument (Integer)
        AnnotatedType secondArg = ConfigMappingInterface.typeOfParameter(annotatedType, 1);
        assertNotNull("Second generic argument should not be null", secondArg);
        assertEquals("Second generic argument should be Integer", Integer.class, secondArg.getType());

        // Verify that an out‑of‑range index returns null (implementation‑defined behaviour)
        // The method is expected to return null rather than throwing an exception for invalid indexes.
        AnnotatedType outOfRange = ConfigMappingInterface.typeOfParameter(annotatedType, 2);
        assertNull("Out‑of‑range index should return null", outOfRange);
    }
}
