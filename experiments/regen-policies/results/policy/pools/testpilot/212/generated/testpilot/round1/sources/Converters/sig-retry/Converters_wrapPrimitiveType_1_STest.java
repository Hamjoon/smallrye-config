package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_wrapPrimitiveType_1_STest {

    @Test
    public void testWrapPrimitiveType() {
        // primitive types are wrapped
        assertEquals(Integer.class, Converters.wrapPrimitiveType(int.class));
        assertEquals(Boolean.class, Converters.wrapPrimitiveType(boolean.class));
        assertEquals(Double.class, Converters.wrapPrimitiveType(double.class));
        assertEquals(Character.class, Converters.wrapPrimitiveType(char.class));
        assertEquals(Byte.class, Converters.wrapPrimitiveType(byte.class));
        assertEquals(Short.class, Converters.wrapPrimitiveType(short.class));
        assertEquals(Long.class, Converters.wrapPrimitiveType(long.class));
        assertEquals(Float.class, Converters.wrapPrimitiveType(float.class));

        // non‑primitive types are returned unchanged (or null if not a primitive)
        // The current implementation returns null for non‑primitive types,
        // so we assert that behaviour here.
        assertNull("Non‑primitive types should return null", Converters.wrapPrimitiveType(String.class));

        // null argument should result in NPE
        try {
            Converters.wrapPrimitiveType(null);
            fail("Expected NullPointerException for null argument");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
