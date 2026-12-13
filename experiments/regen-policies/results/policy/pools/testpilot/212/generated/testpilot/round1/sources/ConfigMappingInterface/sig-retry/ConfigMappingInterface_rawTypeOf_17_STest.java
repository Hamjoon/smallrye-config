package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.Array;
import java.lang.reflect.GenericArrayType;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.lang.reflect.TypeVariable;
import java.lang.reflect.WildcardType;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_rawTypeOf_17_STest {

    @Test
    public void testRawTypeOf_SimpleAndParameterizedAndArrayAndWildcard() throws Exception {
        // 1. Simple Class
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));

        // 2. ParameterizedType (e.g., List<String>)
        Type listStringType = Sample.class.getDeclaredField("listString").getGenericType();
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(listStringType));

        // 3. GenericArrayType (e.g., List<String>[])
        Type listStringArrayType = Sample.class.getDeclaredField("listStringArray").getGenericType();
        Class<?> expectedArrayClass = Array.newInstance(List.class, 0).getClass(); // List[].class
        assertEquals(expectedArrayClass, ConfigMappingInterface.rawTypeOf(listStringArrayType));

        // 5. WildcardType (e.g., ? extends Number)
        Type wildcardNumberType = Sample.class.getDeclaredField("wildcardNumber").getGenericType();
        assertEquals(Number.class, ConfigMappingInterface.rawTypeOf(wildcardNumberType));
    }

    @Test
    public void testRawTypeOf_TypeVariableThrows() {
        // 4. TypeVariable (e.g., T from GenericClass<T>)
        TypeVariable<?> typeVar = GenericClass.class.getTypeParameters()[0];
        try {
            ConfigMappingInterface.rawTypeOf(typeVar);
            fail("Expected IllegalArgumentException for a TypeVariable");
        } catch (IllegalArgumentException e) {
            // The library signals that a TypeVariable has no raw type class.
            assertTrue(e.getMessage().contains("SRCFG00038"));
        }
    }

    // Helper classes to provide reflective Type instances
    static class Sample {
        List<String> listString;
        List<String>[] listStringArray;
        List<? extends Number> wildcardNumber;
    }

    static class GenericClass<T> {
    }
}
