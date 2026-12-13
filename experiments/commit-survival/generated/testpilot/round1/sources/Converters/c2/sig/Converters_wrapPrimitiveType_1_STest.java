package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link Converters#wrapPrimitiveType(Class)}.
 */
public class Converters_wrapPrimitiveType_1_STest {

    @Test
    public void testWrapPrimitiveType() {
        // Mapping of primitive types to their expected wrapper classes
        Map<Class<?>, Class<?>> primitiveToWrapper = new HashMap<>();
        primitiveToWrapper.put(boolean.class, Boolean.class);
        primitiveToWrapper.put(byte.class, Byte.class);
        primitiveToWrapper.put(short.class, Short.class);
        primitiveToWrapper.put(char.class, Character.class);
        primitiveToWrapper.put(int.class, Integer.class);
        primitiveToWrapper.put(long.class, Long.class);
        primitiveToWrapper.put(float.class, Float.class);
        primitiveToWrapper.put(double.class, Double.class);
        primitiveToWrapper.put(void.class, Void.class);

        // Verify that each primitive type is correctly wrapped
        for (Map.Entry<Class<?>, Class<?>> entry : primitiveToWrapper.entrySet()) {
            Class<?> primitive = entry.getKey();
            Class<?> expectedWrapper = entry.getValue();
            Class<?> actualWrapper = Converters.wrapPrimitiveType(primitive);
            assertEquals("Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName(),
                    expectedWrapper, actualWrapper);
        }

        // Non‑primitive types should be returned unchanged
        Class<?>[] nonPrimitives = { String.class, Object.class, Integer.class, Converters.class };
        for (Class<?> nonPrimitive : nonPrimitives) {
            Class<?> result = Converters.wrapPrimitiveType(nonPrimitive);
            assertSame("Non‑primitive type " + nonPrimitive.getName() + " should be returned unchanged",
                    nonPrimitive, result);
        }
    }
}
