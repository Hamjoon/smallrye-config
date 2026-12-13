package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.Type;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_rawTypeOf_15_STest {

    // Helper class to expose various generic types via reflection
    private static class Sample {
        List<String> listField;
        String[] stringArrayField;
        List<String>[] genericArrayField;
    }

    @Test
    public void testRawTypeOf() {
        // 1. Simple class type
        Type stringType = String.class;
        Class<?> stringRaw = ConfigMappingInterface.rawTypeOf(stringType);
        assertEquals("Raw type of String.class should be String.class", String.class, stringRaw);

        // 2. Parameterized type (e.g., List<String>)
        try {
            Type listType = Sample.class.getDeclaredField("listField").getGenericType();
            Class<?> listRaw = ConfigMappingInterface.rawTypeOf(listType);
            assertEquals("Raw type of List<String> should be List.class", List.class, listRaw);
        } catch (NoSuchFieldException e) {
            fail("Failed to obtain listField generic type: " + e);
        }

        // 3. Plain array type (String[])
        try {
            Type stringArrayType = Sample.class.getDeclaredField("stringArrayField").getGenericType();
            Class<?> stringArrayRaw = ConfigMappingInterface.rawTypeOf(stringArrayType);
            assertEquals("Raw type of String[] should be String[].class", String[].class, stringArrayRaw);
        } catch (NoSuchFieldException e) {
            fail("Failed to obtain stringArrayField generic type: " + e);
        }

        // 4. Generic array type (List<String>[])
        try {
            Type genericArrayType = Sample.class.getDeclaredField("genericArrayField").getGenericType();
            Class<?> genericArrayRaw = ConfigMappingInterface.rawTypeOf(genericArrayType);
            // The raw component type of List<String>[] is List, so the raw array type is List[]
            assertEquals("Raw type of List<String>[] should be List[].class", List[].class, genericArrayRaw);
        } catch (NoSuchFieldException e) {
            fail("Failed to obtain genericArrayField generic type: " + e);
        }
    }
}
