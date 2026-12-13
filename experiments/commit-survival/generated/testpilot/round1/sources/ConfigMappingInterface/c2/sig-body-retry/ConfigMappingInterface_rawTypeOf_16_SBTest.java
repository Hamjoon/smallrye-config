package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.lang.reflect.*;
import java.util.List;

import static org.junit.Assert.*;

public class ConfigMappingInterface_rawTypeOf_16_SBTest {

    // -------------------------------------------------------------------------
    // Helper fields used to obtain various Type instances via reflection
    // -------------------------------------------------------------------------
    private List<String> paramList;                     // ParameterizedType
    private List<String>[] genericArray;                // GenericArrayType
    private List<? extends Number> wildcardList;        // WildcardType (as argument)

    // Helper generic method to obtain a TypeVariable instance
    public <T> T typeVariableMethod() {
        return null;
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // 1. Simple Class case
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));

        // 2. ParameterizedType case -> should return the raw class (List)
        Field paramField = ConfigMappingInterface_rawTypeOf_16_SBTest.class.getDeclaredField("paramList");
        Type paramType = paramField.getGenericType(); // java.util.List<java.lang.String>
        assertTrue(paramType instanceof ParameterizedType);
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(paramType));

        // 3. GenericArrayType case -> should return an array class whose component type is the raw type
        Field arrayField = ConfigMappingInterface_rawTypeOf_16_SBTest.class.getDeclaredField("genericArray");
        Type arrayType = arrayField.getGenericType(); // java.util.List<java.lang.String>[]
        assertTrue(arrayType instanceof GenericArrayType);
        Class<?> expectedArrayClass = Array.newInstance(List.class, 0).getClass();
        assertEquals(expectedArrayClass, ConfigMappingInterface.rawTypeOf(arrayType));

        // 4. WildcardType case -> upper bound is Number, so raw type should be Number.class
        Field wildcardField = ConfigMappingInterface_rawTypeOf_16_SBTest.class.getDeclaredField("wildcardList");
        ParameterizedType wildcardParam = (ParameterizedType) wildcardField.getGenericType();
        Type wildcardArg = wildcardParam.getActualTypeArguments()[0]; // ? extends Number
        assertTrue(wildcardArg instanceof WildcardType);
        assertEquals(Number.class, ConfigMappingInterface.rawTypeOf(wildcardArg));

        // 5. Unsupported Type (TypeVariable) -> should throw the ConfigMessages.msg.noRawType exception
        Method typeVarMethod = ConfigMappingInterface_rawTypeOf_16_SBTest.class.getDeclaredMethod("typeVariableMethod");
        Type typeVar = typeVarMethod.getGenericReturnType(); // a TypeVariable
        assertTrue(typeVar instanceof TypeVariable);
        try {
            ConfigMappingInterface.rawTypeOf(typeVar);
            fail("Expected an exception for unsupported TypeVariable");
        } catch (RuntimeException e) {
            // The exact type of the exception is defined by ConfigMessages.msg.noRawType(...)
            // We only assert that an exception is thrown and that its message contains the type name.
            assertTrue(e.getMessage().contains(typeVar.getTypeName()));
        }
    }
}
