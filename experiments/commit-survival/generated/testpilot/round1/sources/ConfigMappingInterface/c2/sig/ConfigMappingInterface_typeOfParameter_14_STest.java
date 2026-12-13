package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_typeOfParameter_14_STest {

    // Helper class containing a parameterized field for reflection
    private static class Dummy {
        Map<String, Integer> map;
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // Obtain the AnnotatedType of the field "map"
        Field field = Dummy.class.getDeclaredField("map");
        AnnotatedType annotatedType = field.getAnnotatedType();

        // First type argument should be String
        AnnotatedType firstArg = ConfigMappingInterface.typeOfParameter(annotatedType, 0);
        assertNotNull("First type argument must not be null", firstArg);
        assertEquals("First type argument should be String", String.class, firstArg.getType());

        // Second type argument should be Integer
        AnnotatedType secondArg = ConfigMappingInterface.typeOfParameter(annotatedType, 1);
        assertNotNull("Second type argument must not be null", secondArg);
        assertEquals("Second type argument should be Integer", Integer.class, secondArg.getType());
    }
}
