package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Field;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingInterface#typeOfParameter(AnnotatedType, int)}.
 */
public class ConfigMappingInterface_typeOfParameter_14_STest {

    // Helper class containing a generic field we can reflect on.
    private static class Dummy {
        // The generic type we will inspect: Map<String, Integer>
        private Map<String, Integer> map;
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // Obtain the AnnotatedType of the generic field.
        Field field = Dummy.class.getDeclaredField("map");
        AnnotatedType annotatedType = field.getAnnotatedType();

        // Extract the first type argument (String) and verify.
        AnnotatedType firstArg = ConfigMappingInterface.typeOfParameter(annotatedType, 0);
        assertNotNull("First type argument should not be null", firstArg);
        assertEquals("First type argument should be String", String.class, firstArg.getType());

        // Extract the second type argument (Integer) and verify.
        AnnotatedType secondArg = ConfigMappingInterface.typeOfParameter(annotatedType, 1);
        assertNotNull("Second type argument should not be null", secondArg);
        assertEquals("Second type argument should be Integer", Integer.class, secondArg.getType());

        // Verify that an out‑of‑range index throws an ArrayIndexOutOfBoundsException
        try {
            ConfigMappingInterface.typeOfParameter(annotatedType, 2);
            fail("Expected ArrayIndexOutOfBoundsException for out‑of‑range index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // Expected exception – test passes
        }
    }
}
