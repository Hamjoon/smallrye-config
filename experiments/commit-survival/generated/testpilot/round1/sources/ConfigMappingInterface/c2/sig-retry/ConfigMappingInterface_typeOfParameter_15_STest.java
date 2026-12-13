package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.WildcardType;
import java.util.List;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_typeOfParameter_15_STest {

    // Helper class used only for reflection‑based type extraction
    static class TestTypes {
        List<String> list;
        Map<String, Integer> map;
        List<? extends Number> wildcardList;

        @SuppressWarnings("unused")
        List<String>[] arrayMethod() {
            return null;
        }
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // 1. Simple (non‑parameterised) type
        Type simple = String.class;
        assertEquals(String.class, ConfigMappingInterface.typeOfParameter(simple, 0));

        // 2. Parameterised type with a single argument (List<String>)
        Field listField = TestTypes.class.getDeclaredField("list");
        Type listType = listField.getGenericType(); // java.util.List<java.lang.String>
        Type listArg = ConfigMappingInterface.typeOfParameter(listType, 0);
        assertEquals(String.class, listArg);

        // 3. Parameterised type with two arguments (Map<String,Integer>)
        Field mapField = TestTypes.class.getDeclaredField("map");
        Type mapType = mapField.getGenericType(); // java.util.Map<java.lang.String, java.lang.Integer>
        Type mapKey = ConfigMappingInterface.typeOfParameter(mapType, 0);
        Type mapValue = ConfigMappingInterface.typeOfParameter(mapType, 1);
        assertEquals(String.class, mapKey);
        assertEquals(Integer.class, mapValue);

        // 4. Wildcard type (List<? extends Number>) – resolve to the upper bound (Number)
        Field wildcardField = TestTypes.class.getDeclaredField("wildcardList");
        Type wildcardType = wildcardField.getGenericType(); // java.util.List<? extends java.lang.Number>
        Type wildcardArg = ConfigMappingInterface.typeOfParameter(wildcardType, 0);
        // If the returned type is a WildcardType, extract its upper bound.
        if (wildcardArg instanceof WildcardType) {
            WildcardType wt = (WildcardType) wildcardArg;
            wildcardArg = wt.getUpperBounds()[0];
        }
        assertEquals(Number.class, wildcardArg);

        // 5. Generic array type (List<String>[])
        Method arrayMethod = TestTypes.class.getDeclaredMethod("arrayMethod");
        Type arrayType = arrayMethod.getGenericReturnType(); // java.util.List<java.lang.String>[]
        Type component = ConfigMappingInterface.typeOfParameter(arrayType, 0);
        // The component type should be a ParameterizedType whose raw type is List
        assertTrue(component instanceof ParameterizedType);
        ParameterizedType pt = (ParameterizedType) component;
        assertEquals(List.class, pt.getRawType());
        // And its single type argument should be String
        assertEquals(String.class, pt.getActualTypeArguments()[0]);
    }
}
