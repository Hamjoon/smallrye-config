package io.smallrye.config;

import io.smallrye.config.SecuritySupport;
import org.junit.Test;
import java.lang.reflect.Constructor;
import static org.junit.Assert.*;

public class SecuritySupport_getDeclaredConstructor_3_STest {

    // A simple class with a private constructor to exercise the reflective lookup.
    private static class Sample {
        private Sample(String s, int i) {
        }
    }

    @Test
    public void testGetDeclaredConstructor() throws Exception {
        // --------------------------------------------------------------------
        // Successful lookup – the constructor exists with the exact signature.
        // --------------------------------------------------------------------
        Constructor<? extends Sample> ctor = SecuritySupport.getDeclaredConstructor(
                Sample.class,
                String.class,
                int.class);

        assertNotNull("Constructor should not be null", ctor);
        assertEquals("Constructor should have two parameters", 2, ctor.getParameterCount());
        assertArrayEquals("Parameter types must match the requested ones",
                new Class<?>[]{String.class, int.class},
                ctor.getParameterTypes());

        // --------------------------------------------------------------------
        // Failure lookup – no constructor matches the supplied parameter types.
        // --------------------------------------------------------------------
        try {
            SecuritySupport.getDeclaredConstructor(Sample.class, double.class);
            fail("Expected NoSuchMethodException because no matching constructor exists");
        } catch (NoSuchMethodException expected) {
            // Expected path – test passes.
        }
    }
}
