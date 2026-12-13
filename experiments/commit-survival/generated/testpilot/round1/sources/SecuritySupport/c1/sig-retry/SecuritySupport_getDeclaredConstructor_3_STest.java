package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Constructor;

public class SecuritySupport_getDeclaredConstructor_3_STest {

    // Simple class with a known constructor for testing
    public static class Sample {
        public Sample(int i, String s) {
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // Positive case: constructor exists
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(
                Sample.class, int.class, String.class);
        assertNotNull("Constructor should not be null", ctor);
        assertEquals("Constructor should have two parameters", 2, ctor.getParameterCount());
        assertArrayEquals("Parameter types should match",
                new Class<?>[]{int.class, String.class},
                ctor.getParameterTypes());

        // Negative case: constructor does not exist -> NoSuchMethodException
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
            fail("Expected NoSuchMethodException for non‑existent constructor");
        } catch (NoSuchMethodException expected) {
            // expected exception
        }
    }
}
