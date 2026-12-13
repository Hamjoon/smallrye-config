package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.hamcrest.Matchers;               // <-- added import
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

public class ConfigMappingInterface_rawTypeOf_16_SBTest {

    // Helper class that provides the various generic Type instances we need for the test
    private static class Sample<T> {
        List<String> list;                 // ParameterizedType
        List<String>[] array;              // GenericArrayType
        List<? extends Number> wildcard;   // ParameterizedType whose argument is a WildcardType
        T typeVar;                         // TypeVariable (unsupported)
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // ----- Class case ----------------------------------------------------
        Class<?> clazzResult = ConfigMappingInterface.rawTypeOf(String.class);
        assertEquals(String.class, clazzResult);

        // ----- ParameterizedType case ----------------------------------------
        Field listField = Sample.class.getDeclaredField("list");
        Type listType = listField.getGenericType(); // should be ParameterizedType
        assertTrue(listType instanceof ParameterizedType);
        Class<?> listRaw = ConfigMappingInterface.rawTypeOf(listType);
        assertEquals(List.class, listRaw);

        // ----- GenericArrayType case -----------------------------------------
        Field arrayField = Sample.class.getDeclaredField("array");
        Type arrayType = arrayField.getGenericType(); // should be GenericArrayType
        assertTrue(arrayType instanceof GenericArrayType);
        Class<?> arrayRaw = ConfigMappingInterface.rawTypeOf(arrayType);
        // The raw type of List<String>[] is List[].class
        assertEquals(List[].class, arrayRaw);

        // ----- WildcardType case ---------------------------------------------
        Field wildcardField = Sample.class.getDeclaredField("wildcard");
        ParameterizedType wildcardParam = (ParameterizedType) wildcardField.getGenericType();
        Type wildcardArg = wildcardParam.getActualTypeArguments()[0]; // should be WildcardType
        assertTrue(wildcardArg instanceof WildcardType);
        Class<?> wildcardRaw = ConfigMappingInterface.rawTypeOf(wildcardArg);
        // Upper bound of "? extends Number" is Number.class
        assertEquals(Number.class, wildcardRaw);

        // ----- Unsupported Type (TypeVariable) case -------------------------
        Field typeVarField = Sample.class.getDeclaredField("typeVar");
        Type typeVar = typeVarField.getGenericType(); // should be TypeVariable
        assertTrue(typeVar instanceof TypeVariable);
        try {
            ConfigMappingInterface.rawTypeOf(typeVar);
            fail("Expected an exception for unsupported TypeVariable");
        } catch (RuntimeException e) {
            // The method uses ConfigMessages.msg.noRawType(type) to build the exception.
            // We only verify that an exception of the expected type is thrown.
            assertThat(e.getMessage(), Matchers.containsString("no raw type"));
        }
    }
}
