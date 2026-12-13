package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Type;
import java.lang.reflect.ParameterizedType;
import java.util.Map;
import java.util.List;

/**
 * Tests for {@link ConfigMappingInterface#typeOfParameter(Type, int)}.
 */
public class ConfigMappingInterface_typeOfParameter_15_SBTest {

    // Helper fields to obtain generic type information via reflection
    private Map<String, Integer> mapField;
    private List<Double> listField;
    private String plainField;

    @Test
    public void testTypeOfParameter() throws Exception {
        // ----- Parameterized type: Map<String, Integer> -----
        Type mapGenericType = this.getClass()
                .getDeclaredField("mapField")
                .getGenericType(); // should be ParameterizedType

        assertTrue("Map field type must be ParameterizedType", mapGenericType instanceof ParameterizedType);
        // index 0 -> key type (String)
        Type keyType = ConfigMappingInterface.typeOfParameter(mapGenericType, 0);
        assertEquals("Key type of Map should be String", String.class, keyType);
        // index 1 -> value type (Integer)
        Type valueType = ConfigMappingInterface.typeOfParameter(mapGenericType, 1);
        assertEquals("Value type of Map should be Integer", Integer.class, valueType);

        // ----- Parameterized type: List<Double> -----
        Type listGenericType = this.getClass()
                .getDeclaredField("listField")
                .getGenericType();

        assertTrue("List field type must be ParameterizedType", listGenericType instanceof ParameterizedType);
        // index 0 -> element type (Double)
        Type elementType = ConfigMappingInterface.typeOfParameter(listGenericType, 0);
        assertEquals("Element type of List should be Double", Double.class, elementType);

        // ----- Non‑parameterized type: String -----
        Type plainType = this.getClass()
                .getDeclaredField("plainField")
                .getGenericType(); // plain String.class

        // For a non‑parameterized type the method should return the type itself,
        // regardless of the index supplied.
        Type result = ConfigMappingInterface.typeOfParameter(plainType, 0);
        assertEquals("Non‑parameterized type should be returned unchanged", String.class, result);
    }
}
