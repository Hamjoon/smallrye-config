package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_wrapPrimitiveType_1_SBTest {

    @Test
    public void testWrapPrimitiveType() {
        // primitive type -> expected wrapper class
        Class<?>[][] mapping = {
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

        for (Class<?>[] pair : mapping) {
            Class<?> primitive = pair[0];
            Class<?> expectedWrapper = pair[1];
            Class<?> actualWrapper = Converters.wrapPrimitiveType(primitive);
            assertThat("Wrapper for primitive " + primitive.getName(),
                    actualWrapper, Matchers.is(expectedWrapper));
        }
    }
}
