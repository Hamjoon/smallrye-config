package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Type;
import java.lang.reflect.Method;
import java.util.List;

public class ConfigMappingInterface_rawTypeOf_16_STest {

    // Helper class to obtain a ParameterizedType via reflection
    static class Dummy {
        public List<String> getList() {
            return null;
        }
    }

    @Test
    public void testRawTypeOf() throws Exception {
        // 1. Simple (non‑parameterized) type
        Type simpleType = String.class;
        Class<?> simpleRaw = ConfigMappingInterface.rawTypeOf(simpleType);
        assertEquals("Raw type of a plain class should be the class itself", String.class, simpleRaw);

        // 2. Parameterized type (e.g., List<String>)
        Method method = Dummy.class.getMethod("getList");
        Type paramType = method.getGenericReturnType(); // this is a ParameterizedType
        Class<?> paramRaw = ConfigMappingInterface.rawTypeOf(paramType);
        assertEquals("Raw type of a parameterized type should be its raw class", List.class, paramRaw);
    }
}
