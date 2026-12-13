package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_wrapPrimitiveType_1_SBTest {

    @Test
    public void testWrapPrimitiveType() {
        // Verify that each primitive type is correctly wrapped
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Character.class, Converters.wrapPrimitiveType(char.class));
        assertEquals(Short.class, Converters.wrapPrimitiveType(short.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Float.class, Converters.wrapPrimitiveType(float.class));
        assertEquals(Double.class, Converters.wrapPrimitiveType(double.class));
        assertEquals(Void.class, Converters.wrapPrimitiveType(void.class));

        // When a non‑primitive class is supplied the method returns null
        // (the internal assert is a Java assert statement which may be disabled at runtime)
        assertNull(Converters.wrapPrimitiveType(String.class));
    }
}
