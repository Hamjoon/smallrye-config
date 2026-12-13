package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Type;
import java.util.Map;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_typeOfParameter_15_STest {

    // Helper class used for reflection – contains fields with generic types.
    private static class Sample {
        Map<String, Integer> map;
        List<Double> list;
        String plain;
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // ----- Parameterized type: Map<String,Integer> -----
        Field mapField = Sample.class.getDeclaredField("map");
        Type mapType = mapField.getGenericType(); // ParameterizedType

        // index 0 -> String
        Type keyType = ConfigMappingInterface.typeOfParameter(mapType, 0);
        assertEquals(String.class, keyType);

        // index 1 -> Integer
        Type valueType = ConfigMappingInterface.typeOfParameter(mapType, 1);
        assertEquals(Integer.class, valueType);

        // index out of range -> should throw an exception (the current implementation throws
        // ArrayIndexOutOfBoundsException). We assert that behaviour.
        try {
            ConfigMappingInterface.typeOfParameter(mapType, 2);
            fail("Expected ArrayIndexOutOfBoundsException for out‑of‑range index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // ----- Parameterized type: List<Double> -----
        Field listField = Sample.class.getDeclaredField("list");
        Type listType = listField.getGenericType(); // ParameterizedType

        // index 0 -> Double
        Type elementType = ConfigMappingInterface.typeOfParameter(listType, 0);
        assertEquals(Double.class, elementType);

        // index out of range -> should throw an exception
        try {
            ConfigMappingInterface.typeOfParameter(listType, 1);
            fail("Expected ArrayIndexOutOfBoundsException for out‑of‑range index");
        } catch (ArrayIndexOutOfBoundsException expected) {
            // expected
        }

        // ----- Non‑parameterized type: String -----
        Field plainField = Sample.class.getDeclaredField("plain");
        Type plainType = plainField.getGenericType(); // Class<String>

        // any index should return the type itself
        Type plainResult = ConfigMappingInterface.typeOfParameter(plainType, 0);
        assertEquals(String.class, plainResult);
        Type plainResult2 = ConfigMappingInterface.typeOfParameter(plainType, 5);
        assertEquals(String.class, plainResult2);
    }
}
