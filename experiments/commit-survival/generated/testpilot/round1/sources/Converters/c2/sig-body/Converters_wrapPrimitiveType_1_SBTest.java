package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_wrapPrimitiveType_1_SBTest {

    @Test
    public void testWrapPrimitiveType() {
        // Verify that each primitive type is correctly wrapped
        Object[][] mapping = {
                {boolean.class, Boolean.class},
                {byte.class, Byte.class},
                {short.class, Short.class},
                {int.class, Integer.class},
                {long.class, Long.class},
                {float.class, Float.class},
                {double.class, Double.class},
                {char.class, Character.class},
                {void.class, Void.class}
        };

        for (Object[] entry : mapping) {
            Class<?> primitive = (Class<?>) entry[0];
            Class<?> expectedWrapper = (Class<?>) entry[1];
            Class<?> actualWrapper = Converters.wrapPrimitiveType(primitive);
            assertEquals("Wrapper for primitive " + primitive.getName(), expectedWrapper, actualWrapper);
        }

        // Verify that a non‑primitive class triggers an AssertionError
        try {
            Converters.wrapPrimitiveType(String.class);
            fail("Expected AssertionError when passing a non‑primitive type");
        } catch (AssertionError expected) {
            // expected outcome
        }
    }
}
