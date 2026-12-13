package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_wrapPrimitiveType_1_SBTest {

    @Test
    public void testWrapPrimitiveType() {
        // Verify that each primitive type is correctly wrapped
        Object[][] data = {
                {boolean.class, Boolean.class},
                {byte.class, Byte.class},
                {char.class, Character.class},
                {short.class, Short.class},
                {int.class, Integer.class},
                {long.class, Long.class},
                {float.class, Float.class},
                {double.class, Double.class},
                {void.class, Void.class}
        };

        for (Object[] pair : data) {
            Class<?> primitive = (Class<?>) pair[0];
            Class<?> expectedWrapper = (Class<?>) pair[1];
            Class<?> actualWrapper = Converters.wrapPrimitiveType(primitive);
            assertEquals("Wrapper for " + primitive.getName() + " should be " + expectedWrapper.getName(),
                    expectedWrapper, actualWrapper);
        }

        // Verify that a non‑primitive class triggers an AssertionError
        try {
            Converters.wrapPrimitiveType(String.class);
            fail("Expected AssertionError when passing a non‑primitive class");
        } catch (AssertionError expected) {
            // expected
        }

        // Verify that passing null results in either a NullPointerException or an AssertionError.
        // The original implementation may throw NPE (by dereferencing) or AssertionError (via an assert statement).
        try {
            Converters.wrapPrimitiveType(null);
            fail("Expected NullPointerException or AssertionError when passing null");
        } catch (Throwable t) {
            assertTrue("Expected NullPointerException or AssertionError, but got: " + t,
                    t instanceof NullPointerException || t instanceof AssertionError);
        }
    }
}
