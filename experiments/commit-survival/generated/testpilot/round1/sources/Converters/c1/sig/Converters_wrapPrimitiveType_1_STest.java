package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_wrapPrimitiveType_1_STest {

    @Test
    public void testWrapPrimitiveType() {
        // Primitive types and their expected wrapper classes
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Short.class, Converters.wrapPrimitiveType(short.class));
        assertEquals(Character.class, Converters.wrapPrimitiveType(char.class));
        assertEquals(Float.class, Converters.wrapPrimitiveType(float.class));
        assertEquals(Double.class, Converters.wrapPrimitiveType(double.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));

        // Non‑primitive types should be returned unchanged
        assertEquals(String.class, Converters.wrapPrimitiveType(String.class));
        assertEquals(Object.class, Converters.wrapPrimitiveType(Object.class));

        // Null input should return null (the current implementation does this)
        assertNull(Converters.wrapPrimitiveType(null));
    }
}
