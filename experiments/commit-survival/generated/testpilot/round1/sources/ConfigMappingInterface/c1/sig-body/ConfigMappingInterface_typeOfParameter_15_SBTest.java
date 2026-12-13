package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.util.Map;

public class ConfigMappingInterface_typeOfParameter_15_SBTest {

    // Helper class to expose generic fields for reflection
    private static class Dummy {
        Map<String, Integer> mapField;
        String stringField;
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // ----- Parameterized type case -----
        Field mapField = Dummy.class.getDeclaredField("mapField");
        Type mapGenericType = mapField.getGenericType();
        assertTrue("mapField type should be ParameterizedType", mapGenericType instanceof ParameterizedType);

        // index 0 -> key type (String)
        Type keyType = ConfigMappingInterface.typeOfParameter(mapGenericType, 0);
        assertEquals("Key type should be String", String.class, keyType);

        // index 1 -> value type (Integer)
        Type valueType = ConfigMappingInterface.typeOfParameter(mapGenericType, 1);
        assertEquals("Value type should be Integer", Integer.class, valueType);

        // ----- Non‑parameterized type case -----
        Field stringField = Dummy.class.getDeclaredField("stringField");
        Type stringGenericType = stringField.getGenericType(); // this is just Class<String>
        // Any index should return the original type because it's not a ParameterizedType
        Type returned = ConfigMappingInterface.typeOfParameter(stringGenericType, 0);
        assertEquals("Non‑parameterized type should be returned unchanged", String.class, returned);
    }
}
