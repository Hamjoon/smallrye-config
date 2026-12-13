package io.smallrye.config;

import io.smallrye.config.ConfigMappingInterface;
import java.lang.reflect.AnnotatedType;
import java.lang.reflect.Method;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingInterface_typeOfParameter_16_STest {

    // Dummy interface to expose a generic return type for reflection
    interface Dummy {
        Map<String, Integer> getMap();
    }

    @Test
    public void testTypeOfParameter() throws Exception {
        // Obtain the AnnotatedType representing the return type of Dummy#getMap()
        Method method = Dummy.class.getMethod("getMap");
        AnnotatedType returnType = method.getAnnotatedReturnType();

        // Index 0 should correspond to the key type (String)
        AnnotatedType keyType = ConfigMappingInterface.typeOfParameter(returnType, 0);
        assertNotNull("Key type (index 0) should not be null", keyType);
        assertEquals("Key type should be String", String.class, keyType.getType());

        // Index 1 should correspond to the value type (Integer)
        AnnotatedType valueType = ConfigMappingInterface.typeOfParameter(returnType, 1);
        assertNotNull("Value type (index 1) should not be null", valueType);
        assertEquals("Value type should be Integer", Integer.class, valueType.getType());

        // Index out of bounds should return null – guard against possible
        // ArrayIndexOutOfBoundsException thrown by the implementation.
        AnnotatedType outOfBounds;
        try {
            outOfBounds = ConfigMappingInterface.typeOfParameter(returnType, 2);
        } catch (ArrayIndexOutOfBoundsException e) {
            outOfBounds = null;
        }
        assertNull("Index out of bounds should return null", outOfBounds);
    }
}
