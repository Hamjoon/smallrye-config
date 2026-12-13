package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

public class ConfigMappingInterface_rawTypeOf_17_SBTest {

    // Helper class to expose various generic signatures as fields
    private static class Sample {
        List<String> listString;                 // ParameterizedType
        List<String>[] arrayOfListString;        // GenericArrayType
        List<? extends Number> wildcardList;    // WildcardType
    }

    // Generic class to obtain a TypeVariable
    private static class Generic<T> {
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // 1. Simple Class
        assertEquals(String.class,
                ConfigMappingInterface.rawTypeOf(String.class));

        // 2. ParameterizedType (List<String>)
        Field listField = Sample.class.getDeclaredField("listString");
        Type listType = listField.getGenericType(); // should be ParameterizedType
        assertTrue(listType instanceof ParameterizedType);
        assertEquals(List.class,
                ConfigMappingInterface.rawTypeOf(listType));

        // 3. GenericArrayType (List<String>[])
        Field arrayField = Sample.class.getDeclaredField("arrayOfListString");
        Type arrayType = arrayField.getGenericType(); // should be GenericArrayType
        assertTrue(arrayType instanceof GenericArrayType);
        Class<?> expectedArrayClass = java.lang.reflect.Array.newInstance(List.class, 0).getClass();
        assertEquals(expectedArrayClass,
                ConfigMappingInterface.rawTypeOf(arrayType));

        // 4. WildcardType (List<? extends Number>)
        Field wildcardField = Sample.class.getDeclaredField("wildcardList");
        Type wildcardType = wildcardField.getGenericType(); // ParameterizedType whose argument is WildcardType
        // Extract the actual WildcardType argument
        Type arg = ((ParameterizedType) wildcardType).getActualTypeArguments()[0];
        assertTrue(arg instanceof WildcardType);
        // The raw type of a wildcard is its upper bound's raw type (Number in this case)
        assertEquals(Number.class,
                ConfigMappingInterface.rawTypeOf(arg));

        // 5. TypeVariable – should trigger the exception path
        TypeVariable<?> typeVar = Generic.class.getTypeParameters()[0];
        try {
            ConfigMappingInterface.rawTypeOf(typeVar);
            fail("Expected an exception for unsupported TypeVariable");
        } catch (RuntimeException e) {
            // The exact exception type is not part of the public API; we only verify that
            // ConfigMessages.msg.noRawType was used to create it.
            assertEquals(ConfigMessages.msg.noRawType(typeVar).getClass(), e.getClass());
        }
    }
}
