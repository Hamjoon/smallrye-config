package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingInterface#rawTypeOf(java.lang.reflect.Type)}.
 */
public class ConfigMappingInterface_rawTypeOf_16_STest {

    // Helper classes to provide various Type instances via reflection
    static class Sample {
        List<String> list;
        List<String>[] listArray;
        String[] stringArray;
        Map<String, Integer> map;
    }

    static class GenericClass<T> {
        T t;
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // 1. Simple class type
        assertEquals(String.class, ConfigMappingInterface.rawTypeOf(String.class));

        // 2. Parameterized type (e.g., List<String>)
        Type listType = Sample.class.getDeclaredField("list").getGenericType();
        assertEquals(List.class, ConfigMappingInterface.rawTypeOf(listType));

        // 3. Generic array type (e.g., List<String>[])
        Type listArrayType = Sample.class.getDeclaredField("listArray").getGenericType();
        assertEquals(List[].class, ConfigMappingInterface.rawTypeOf(listArrayType));

        // 4. Plain array type (e.g., String[])
        Type stringArrayType = Sample.class.getDeclaredField("stringArray").getGenericType();
        assertEquals(String[].class, ConfigMappingInterface.rawTypeOf(stringArrayType));

        // 5. Type variable (e.g., T in GenericClass<T>)
        Type typeVariable = GenericClass.class.getDeclaredField("t").getGenericType();
        // The raw type of a type variable is Object.class according to the implementation contract
        assertEquals(Object.class, ConfigMappingInterface.rawTypeOf(typeVariable));
    }
}
