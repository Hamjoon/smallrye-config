package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.hamcrest.Matchers;               // <-- added import
import static org.junit.Assert.*;
import java.lang.reflect.*;
import java.util.List;

public class ConfigMappingInterface_rawTypeOf_15_SBTest {

    // Helper class containing various generic fields used for reflection
    static class Sample<T> {
        public List<String> list;
        public List<String>[] listArray;
        public List<? extends Number> wildList;
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // 1. Simple Class type
        Class<?> classType = String.class;
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(classType));

        // 2. ParameterizedType (e.g., List<String>)
        Field listField = Sample.class.getDeclaredField("list");
        ParameterizedType paramType = (ParameterizedType) listField.getGenericType();
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(paramType));

        // 3. GenericArrayType (e.g., List<String>[])
        Field listArrayField = Sample.class.getDeclaredField("listArray");
        GenericArrayType genericArrayType = (GenericArrayType) listArrayField.getGenericType();
        // The raw type of List<String>[] should be List[].class
        assertEquals(List[].class, ConfigMappingInterface.rawTypeOf(genericArrayType));

        // 4. WildcardType (e.g., List<? extends Number>)
        Field wildListField = Sample.class.getDeclaredField("wildList");
        ParameterizedType wildListParam = (ParameterizedType) wildListField.getGenericType();
        WildcardType wildcardType = (WildcardType) wildListParam.getActualTypeArguments()[0];
        // Upper bound of ? extends Number is Number
        assertEquals(Number.class, ConfigMappingInterface.rawTypeOf(wildcardType));

        // 5. Unsupported Type (TypeVariable) – should throw the configured exception
        TypeVariable<?> typeVariable = Sample.class.getTypeParameters()[0]; // T
        try {
            ConfigMappingInterface.rawTypeOf(typeVariable);
            fail("Expected an exception for unsupported TypeVariable");
        } catch (Exception e) {
            // ConfigMessages.msg.noRawType throws an IllegalArgumentException
            assertTrue(e instanceof IllegalArgumentException);
            // Verify the message contains the type name
            assertThat(e.getMessage(), Matchers.containsString(typeVariable.getTypeName()));
        }
    }
}
